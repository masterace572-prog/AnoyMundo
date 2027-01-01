package com.xlox.utils;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * The Android ID presented to the game inside the loader's virtual container.
 *
 * <p>Stored in a plain state file (not SharedPreferences) because the host UI
 * process and the virtual game process must read each other's writes fresh:
 * SharedPreferences caches are per-process, this file is re-read on every
 * snapshot and written atomically, so a change made in Settings is visible to
 * the game process on its next start.</p>
 *
 * <p>When disabled (the default) nothing is presented: the game keeps seeing
 * the device's original Android ID exactly as before this feature existed.</p>
 */
public final class DeviceIdentity {

    private static final String TAG = "DeviceIdentity";
    private static final String STATE_FILE = "device_identity.state";
    private static final String LOCK_FILE = "device_identity.lock";
    /** Upper bound for the cross-process state lock; writes never block longer. */
    private static final long STATE_LOCK_TIMEOUT_MS = 1500L;
    private static final Object LOCK = new Object();
    private static final SecureRandom RANDOM = new SecureRandom();

    private DeviceIdentity() {
    }

    /** One fresh read of the identity state plus the device's original ID. */
    public static final class Snapshot {
        public final boolean enabled;
        /** Chosen custom ID (lowercase 16 hex) or "" when none is chosen. */
        public final String currentId;
        /** Custom ID last confirmed inside the game process, or "" if never. */
        public final String appliedId;
        /** The device's real Android ID, or null when the system gives none. */
        public final String originalId;

        Snapshot(boolean enabled, String currentId, String appliedId, String originalId) {
            this.enabled = enabled;
            this.currentId = currentId;
            this.appliedId = appliedId;
            this.originalId = originalId;
        }

        public boolean hasCustom() {
            return enabled && isValidId(currentId);
        }

        /**
         * The ID the game will present from now on: the chosen custom ID when
         * one is set (this is what Settings shows, so after a restart the old
         * ID is gone from the UI), otherwise the device's original ID.
         */
        public String effectiveId() {
            if (hasCustom()) return currentId;
            return originalId != null ? originalId : "";
        }

        /** True while the chosen ID has not yet been confirmed inside the game. */
        public boolean awaitsApply() {
            return hasCustom() && !currentId.equals(appliedId);
        }
    }

    // ------------------------------------------------------------ public API

    /** Fresh snapshot. Never throws: unreadable state reads as "original". */
    public static Snapshot snapshot(Context context) {
        boolean enabled = false;
        String current = "";
        String applied = "";
        synchronized (LOCK) {
            String[] state = readState(context);
            if (state != null) {
                enabled = "1".equals(state[0]);
                current = state[1];
                applied = state[2];
            }
        }
        return new Snapshot(enabled, current, applied, readOriginalId(context));
    }

    /** A new random Android ID: 16 lowercase hex characters (8 random bytes). */
    public static String generateId() {
        byte[] bytes = new byte[8];
        RANDOM.nextBytes(bytes);
        StringBuilder out = new StringBuilder(16);
        for (byte b : bytes) {
            out.append(Character.forDigit((b >> 4) & 0xF, 16));
            out.append(Character.forDigit(b & 0xF, 16));
        }
        return out.toString();
    }

    /** True for a well-formed Android ID (16 hex characters, either case). */
    public static boolean isValidId(String id) {
        if (id == null || id.length() != 16) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex) return false;
        }
        return true;
    }

    /**
     * Chooses {@code newId} as the ID the game will present next. The applied
     * marker is deliberately left alone: until the game process confirms the
     * new ID, the snapshot still reports that a restart + game launch is due.
     *
     * @return false (changing nothing) when the ID is malformed or unsavable.
     */
    public static boolean beginChange(Context context, String newId) {
        if (!isValidId(newId)) {
            Log.w(TAG, "Refused malformed device ID");
            return false;
        }
        String normalized = newId.toLowerCase(Locale.ROOT);
        synchronized (LOCK) {
            try (StateLock ignored = acquireStateLock(context)) {
                String[] state = readState(context);
                String applied = state != null ? state[2] : "";
                return writeState(context, true, normalized, applied);
            }
        }
    }

    /** Drops the custom ID: the game goes back to the device's original ID. */
    public static boolean restoreOriginal(Context context) {
        synchronized (LOCK) {
            try (StateLock ignored = acquireStateLock(context)) {
                return writeState(context, false, "", "");
            }
        }
    }

    /**
     * Called from the virtual game process once the chosen ID has actually
     * been presented to the game. Preserves the rest of the state.
     */
    public static void markApplied(Context context, String appliedId) {
        if (!isValidId(appliedId)) return;
        String normalized = appliedId.toLowerCase(Locale.ROOT);
        synchronized (LOCK) {
            try (StateLock ignored = acquireStateLock(context)) {
                String[] state = readState(context);
                boolean enabled = state != null && "1".equals(state[0]);
                String current = state != null ? state[1] : "";
                if (!writeState(context, enabled, current, normalized)) {
                    Log.e(TAG, "Could not record the applied device ID; Settings may keep showing it as pending");
                }
            }
        }
    }

    /** Called from the virtual game process when no custom ID is in use. */
    public static void markCleared(Context context) {
        synchronized (LOCK) {
            try (StateLock ignored = acquireStateLock(context)) {
                String[] state = readState(context);
                if (state == null || state[2].isEmpty()) return;
                if (!writeState(context, "1".equals(state[0]), state[1], "")) {
                    Log.e(TAG, "Could not clear the applied device ID marker");
                }
            }
        }
    }

    /** The device's real Android ID as this process sees it, or null. */
    static String readOriginalId(Context context) {
        try {
            String id = Settings.Secure.getString(
                    context.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (id == null) return null;
            id = id.trim();
            return id.isEmpty() ? null : id;
        } catch (Throwable ignored) {
            // Settings may be unreachable in the virtual process; the host
            // process is the only reader that displays this value.
            return null;
        }
    }

    // ------------------------------------------------------------ state file

    private static File stateFile(Context context) {
        return new File(context.getFilesDir(), STATE_FILE);
    }

    /** @return {enabled ("1"/"0"), current, applied} or null when unreadable. */
    private static String[] readState(Context context) {
        File file = stateFile(context);
        if (!file.isFile()) return null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String enabled = "0";
            String current = "";
            String applied = "";
            String line;
            while ((line = reader.readLine()) != null) {
                int split = line.indexOf('=');
                if (split <= 0) continue;
                String key = line.substring(0, split).trim();
                String value = line.substring(split + 1).trim();
                if ("enabled".equals(key)) enabled = value;
                else if ("current".equals(key)) current = value.toLowerCase(Locale.ROOT);
                else if ("applied".equals(key)) applied = value.toLowerCase(Locale.ROOT);
            }
            // Self-heal a corrupt/tampered state: an enabled flag without a
            // well-formed ID (or a malformed applied marker) reads as the
            // original ID instead of a half-broken custom state.
            if ("1".equals(enabled) && !isValidId(current)) {
                enabled = "0";
                current = "";
                applied = "";
            } else if (!isValidId(applied)) {
                applied = "";
            }
            return new String[]{enabled, current, applied};
        } catch (Throwable t) {
            Log.w(TAG, "Could not read device ID state (" + t.getClass().getSimpleName() + ")");
            return null;
        }
    }

    private static boolean writeState(Context context, boolean enabled, String current, String applied) {
        String body = "enabled=" + (enabled ? "1" : "0") + "\n"
                + "current=" + current + "\n"
                + "applied=" + applied + "\n";
        try {
            File target = stateFile(context);
            File temp = new File(context.getFilesDir(), STATE_FILE + ".tmp");
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
                out.flush();
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) {
                // Rename can fail across filesystems quirks; fall back to a
                // direct write so the user's change is never silently lost.
                try (FileOutputStream out = new FileOutputStream(target)) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                    out.getFD().sync();
                }
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
            syncDirectory(context.getFilesDir());
            return verifyWrittenState(context, enabled, current);
        } catch (Throwable t) {
            Log.w(TAG, "Could not save device ID state (" + t.getClass().getSimpleName() + ")");
            return false;
        }
    }

    /**
     * Reads the state back after a write: a save only reports success
     * when the file on disk really holds the new enabled/current
     * values, so the UI never promises a change that did not stick.
     * The applied marker is not compared: the game process may
     * legitimately advance it concurrently.
     */
    private static boolean verifyWrittenState(Context context, boolean enabled, String current) {
        String[] state = readState(context);
        if (state == null) {
            Log.e(TAG, "Device ID state could not be read back after saving");
            return false;
        }
        String expectedCurrent = current == null ? "" : current.toLowerCase(Locale.ROOT);
        if ("1".equals(state[0]) != enabled || !expectedCurrent.equals(state[1])) {
            Log.e(TAG, "Device ID state read-back did not match the saved value");
            return false;
        }
        return true;
    }

    /** Best-effort fsync of a directory so a rename itself survives a crash. */
    private static void syncDirectory(File dir) {
        java.io.FileDescriptor fd = null;
        try {
            fd = android.system.Os.open(dir.getAbsolutePath(), android.system.OsConstants.O_RDONLY, 0);
            android.system.Os.fsync(fd);
        } catch (Throwable ignored) {
            // Best effort only.
        } finally {
            if (fd != null) {
                try {
                    android.system.Os.close(fd);
                } catch (Throwable ignored) {
                    // Best effort only.
                }
            }
        }
    }

    /**
     * Cross-process guard for read-modify-write state updates: the host
     * UI process and the virtual game process both write this file, and
     * the in-process lock alone cannot stop the game process from
     * clobbering a newer host write (or vice versa). Acquisition is
     * time-bounded and fail-open — when the lock cannot be had within
     * the timeout the update proceeds under the in-process lock only,
     * so a game call is never blocked indefinitely on this.
     */
    private static final class StateLock implements AutoCloseable {
        private final RandomAccessFile raf;
        private final FileLock lock;

        StateLock(RandomAccessFile raf, FileLock lock) {
            this.raf = raf;
            this.lock = lock;
        }

        @Override
        public void close() {
            if (lock != null) {
                try {
                    lock.release();
                } catch (Throwable ignored) {
                    // Closing the file releases it anyway.
                }
            }
            if (raf != null) {
                try {
                    raf.close();
                } catch (Throwable ignored) {
                    // Nothing useful left to do.
                }
            }
        }
    }

    private static StateLock acquireStateLock(Context context) {
        RandomAccessFile raf = null;
        try {
            raf = new RandomAccessFile(new File(context.getFilesDir(), LOCK_FILE), "rw");
            FileChannel channel = raf.getChannel();
            long deadline = System.currentTimeMillis() + STATE_LOCK_TIMEOUT_MS;
            while (true) {
                FileLock lock = null;
                try {
                    lock = channel.tryLock();
                } catch (OverlappingFileLockException ignored) {
                    lock = null;
                }
                if (lock != null) return new StateLock(raf, lock);
                if (System.currentTimeMillis() >= deadline) break;
                Thread.sleep(50L);
            }
            Log.w(TAG, "Timed out waiting for the device ID state lock; proceeding without it");
        } catch (Throwable t) {
            Log.w(TAG, "Device ID state lock unavailable (" + t.getClass().getSimpleName() + ")");
            if (raf != null) {
                try {
                    raf.close();
                } catch (Throwable ignored) {
                    // Nothing useful left to do.
                }
            }
        }
        return new StateLock(null, null);
    }
}
