package com.xlox.jfloat;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;
import android.util.Log;

import com.xlox.utils.GameTarget;
import com.xlox.utils.LibManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Owns the Java floating mode overlay lifecycle for the loader UI:
 *
 *   begin()       - start the Overlay service (ESP canvas + socket server).
 *                   Called right before the game launch so the server is
 *                   already listening when the daemon attaches.
 *   startDaemon() - execute the library package's sock64 ESP daemon with
 *                   0777 permissions once the game is running; it finds the
 *                   virtual game process and connects to the socket server.
 *   showMenu()    - start the floating icon / mod menu (and stop it cleanly).
 *   stop()        - tear everything down (game stopped or launch failed).
 *
 * The menu appears MENU_DELAY_MS after the game has launched.
 */
public final class FloatRuntime {

    private static final String TAG = "FloatRuntime";

    /** The floating menu opens ~5 s after the game has launched. */
    public static final long MENU_DELAY_MS = 5000L;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static boolean active;
    private static boolean menuShown;

    private static final Runnable showMenu = new Runnable() {
        @Override
        public void run() {
            Context app = pendingApp;
            if (!active || app == null) return;
            menuShown = true;
            try {
                app.startService(new Intent(app, FloatMenu.class));
                Log.i(TAG, "Floating menu shown");
            } catch (Throwable t) {
                Log.e(TAG, "Could not start the floating menu", t);
            }
        }
    };

    private static Context pendingApp;

    /** The sock64 ESP daemon process (Java floating mode only). */
    private static Process daemon;
    private static Thread supervisor;

    /** The daemon's last output line - drawn on the overlay's waiting status. */
    private static volatile String daemonStatus = "";

    /**
     * The daemon's own last printed line (e.g. "Game is not running"). Kept
     * separate so supervisor messages ("exited, retrying") never overwrite
     * the daemon's actual reason on the overlay.
     */
    private static volatile String lastDaemonLine = "";

    /** Written by BoxApplication inside the virtual game process (same uid). */
    private static final String PROC_STATUS_FILE = "jfloat_proc_status.txt";
    /** Older reports describe a previous game launch - ignore them. */
    private static final long PROC_STATUS_MAX_AGE_MS = 3 * 60_000L;
    /** Patched-with-the-stub-name copy of sock64 (the original stays pristine). */
    private static final String PATCHED_NAME = "sock64.patched";

    private FloatRuntime() {
    }

    /** Last daemon output line, for the overlay's waiting status. */
    public static String daemonStatus() {
        return daemonStatus;
    }

    public static synchronized boolean isActive() {
        return active;
    }

    /** Start the socket server + transparent ESP canvas. Idempotent. */
    public static synchronized void begin(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (active) return;
        active = true;
        menuShown = false;
        try {
            app.startService(new Intent(app, Overlay.class));
            Log.i(TAG, "Java floating mode: overlay server starting");
        } catch (Throwable t) {
            active = false;
            Log.e(TAG, "Could not start the overlay service", t);
        }
    }

    /** Show the floating icon/menu MENU_DELAY_MS from now (once per begin()). */
    public static synchronized void scheduleMenu(Context context) {
        if (!active) return;
        pendingApp = context.getApplicationContext();
        main.removeCallbacks(showMenu);
        main.postDelayed(showMenu, MENU_DELAY_MS);
    }

    /**
     * Execute the library package's sock64 ESP daemon. It runs as the
     * loader's uid, finds the virtual game process (same uid - the container
     * hosts it) and connects to the Overlay socket server. Idempotent.
     *
     * The daemon one-shot scans for the game (pidof + /proc cmdline) and
     * exits when it finds nothing, so a supervisor restarts it until the
     * socket reports a connection (game boot takes a while), keeps it alive
     * while connected, and restarts it if it dies mid-game. For the scan to
     * hit, BoxApplication renames the virtual game process to the game
     * package name (the container can leave it as "com.xlox:stubN") and
     * reports the outcome in a status file; when the rename did not stick,
     * the supervisor patches a copy of sock64 to scan for the stub's real
     * OS name instead.
     */
    public static synchronized void startDaemon(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (!active) return;
        if (supervisor != null && supervisor.isAlive()) return;
        daemonStatus = "";
        lastDaemonLine = "";
        supervisor = new Thread(() -> supervise(app), "jfloat-daemon");
        supervisor.setDaemon(true);
        supervisor.start();
    }

    /** Supervise sock64: (re)start it until the ESP socket connects. */
    private static void supervise(Context app) {
        File sock = LibManager.sock64File(app);
        if (!sock.isFile()) {
            daemonStatus = "sock64 missing from library";
            Log.w(TAG, "sock64 missing from the library package - ESP daemon not started");
            return;
        }
        int attempts = 0;
        boolean everConnected = false;
        String procReport = null;
        while (active && attempts < 40) {
            attempts++;
            procReport = readProcReport(app);
            // When the game process could not take the package name, patch a
            // copy of sock64 to scan for the stub's real OS name instead.
            File binary = patchDaemonForProcess(sock, procReport);
            try {
                // The ESP daemon is executed, not dlopen()'d: it needs 0777.
                Os.chmod(binary.getAbsolutePath(), 0777);
            } catch (Throwable t) {
                //noinspection ResultOfMethodCallIgnored
                binary.setExecutable(true, false);
            }
            Process process;
            try {
                process = new ProcessBuilder(binary.getAbsolutePath())
                        .directory(binary.getParentFile())
                        .redirectErrorStream(true)
                        .start();
            } catch (Throwable t) {
                daemonStatus = "sock64 failed to start";
                Log.e(TAG, "Could not execute sock64", t);
                if (!sleepQuietly(3000)) break;
                continue;
            }
            synchronized (FloatRuntime.class) {
                daemon = process;
            }
            Log.i(TAG, "sock64 ESP daemon started (attempt " + attempts + ")");
            daemonStatus = lastDaemonLine.isEmpty()
                    ? "sock64 running, scanning for the game" : lastDaemonLine;
            // Drain the daemon's output into logcat (a full pipe would stall
            // it) and keep the last line visible on the overlay. This blocks
            // until the daemon exits.
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    Log.d(TAG, "sock64: " + line);
                    lastDaemonLine = line;
                    daemonStatus = line;
                }
            } catch (Throwable ignored) {
                // Pipe closed because the daemon died or was stopped.
            }
            int code = -1;
            try {
                code = process.waitFor();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            synchronized (FloatRuntime.class) {
                if (daemon == process) daemon = null;
            }
            if (!active || Thread.currentThread().isInterrupted()) break;
            boolean wasConnected = Overlay.nativeLoaded && Overlay.isConnected();
            if (wasConnected) {
                // The daemon attached to the game once: it gets restarted for
                // as long as the overlay runs. The 40-try cap only guards the
                // initial "find the game" phase.
                everConnected = true;
                attempts = 0;
            }
            Log.w(TAG, "sock64 exited (code " + code + ", wasConnected=" + wasConnected + ")");
            // Keep the daemon's own last words AND the game-process report
            // visible - "exit 0, retrying" alone hides the real reason (e.g.
            // "Game is not running" because the stub keeps its OS name).
            String diag = procReport == null ? "no proc report" : shortReport(procReport);
            daemonStatus = (lastDaemonLine.isEmpty() ? "" : lastDaemonLine + " · ")
                    + "exit " + code + (wasConnected ? ", reconnecting" : ", retry " + attempts)
                    + " · " + diag;
            if (!sleepQuietly(2500)) break;
        }
        if (active && !everConnected && !Overlay.isConnected()) {
            // Out of tries without ever attaching: say so, with the daemon's
            // own last words, instead of going quiet.
            String diag = procReport == null ? "no proc report" : shortReport(procReport);
            daemonStatus = (lastDaemonLine.isEmpty() ? "" : lastDaemonLine + " · ")
                    + "gave up · " + diag + " - restart the game";
            Log.e(TAG, "sock64 never attached after " + attempts + " attempts - giving up");
        }
    }

    /** The virtual game process's latest report, or null when none is fresh. */
    private static String readProcReport(Context app) {
        try {
            File file = new File(app.getFilesDir(), PROC_STATUS_FILE);
            if (!file.isFile() || file.length() <= 0 || file.length() > 512) return null;
            byte[] data = readBytes(file);
            if (data == null) return null;
            String body = new String(data, StandardCharsets.US_ASCII).trim();
            String[] head = body.split(" ", 3);
            if (head.length < 3 || !"v1".equals(head[0])) return null;
            long at = Long.parseLong(head[1]);
            if (Math.abs(System.currentTimeMillis() - at) > PROC_STATUS_MAX_AGE_MS) return null;
            return head[2];
        } catch (Throwable t) {
            return null;
        }
    }

    /** "com.xlox:stub3 FAIL" from "cb=.. os=com.xlox:stub3->com.xlox:stub3 rn=FAIL". */
    private static String shortReport(String report) {
        String os = fieldOf(report, "os=");
        String rn = fieldOf(report, "rn=");
        if (os == null) return report.length() <= 28 ? report : report.substring(0, 28);
        int arrow = os.indexOf("->");
        String current = (arrow >= 0 ? os.substring(arrow + 2) : os);
        return current + (rn == null ? "" : " " + rn);
    }

    private static String fieldOf(String report, String key) {
        for (String part : report.split(" ")) {
            if (part.startsWith(key)) return part.substring(key.length());
        }
        return null;
    }

    /**
     * When the game process's rename to the package name did not stick (the
     * stub keeps its own OS name), the daemon's package-name scan can never
     * hit. Patch a COPY of sock64 in place: overwrite every occurrence of the
     * hardcoded package string with the stub's real OS name (NUL-padded to
     * the same length, so the binary layout never moves). The original
     * sock64 stays untouched; the copy is rewritten only when it differs.
     */
    private static File patchDaemonForProcess(File sock, String report) {
        if (report == null) return sock;
        String os = fieldOf(report, "os=");
        if (os == null) return sock;
        int arrow = os.indexOf("->");
        String current = (arrow >= 0 ? os.substring(arrow + 2) : os).trim();
        String game = GameTarget.BGMI.packageName;
        // The rename took effect (or the name is unknown): the original scan works.
        if (current.isEmpty() || current.equals(game)) return sock;
        // Only sane /proc cmdline names become binary patches.
        if (!current.matches("[A-Za-z0-9_.:]{1,16}")) return sock;
        byte[] needle = game.getBytes(StandardCharsets.US_ASCII);
        if (current.length() > needle.length) return sock;
        byte[] binary = readBytes(sock);
        if (binary == null) return sock;
        byte[] replacement = new byte[needle.length]; // NUL-padded: C strings terminate
        System.arraycopy(current.getBytes(StandardCharsets.US_ASCII), 0, replacement, 0, current.length());
        int sites = replaceAll(binary, needle, replacement);
        if (sites == 0) return sock;
        File patched = new File(sock.getParentFile(), PATCHED_NAME);
        byte[] existing = patched.isFile() && patched.length() == binary.length ? readBytes(patched) : null;
        if (existing != null && java.util.Arrays.equals(existing, binary)) return patched;
        if (!writeBytes(patched, binary)) {
            Log.w(TAG, "Could not write the patched sock64");
            return sock;
        }
        Log.i(TAG, "sock64 patched: " + game + " -> " + current + " (" + sites + " site(s))");
        return patched;
    }

    private static int replaceAll(byte[] haystack, byte[] needle, byte[] replacement) {
        int count = 0;
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            boolean match = true;
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                System.arraycopy(replacement, 0, haystack, i, needle.length);
                i += needle.length - 1;
                count++;
            }
        }
        return count;
    }

    private static byte[] readBytes(File file) {
        try {
            byte[] data = new byte[(int) file.length()];
            int offset = 0;
            try (FileInputStream in = new FileInputStream(file)) {
                while (offset < data.length) {
                    int read = in.read(data, offset, data.length - offset);
                    if (read <= 0) break;
                    offset += read;
                }
            }
            return offset == data.length ? data : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean writeBytes(File file, byte[] data) {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static synchronized void stopDaemon() {
        Thread thread = supervisor;
        supervisor = null;
        if (thread != null) thread.interrupt();
        Process process = daemon;
        daemon = null;
        if (process != null) {
            try {
                process.destroy();
            } catch (Throwable ignored) {
            }
        }
        daemonStatus = "";
        lastDaemonLine = "";
    }

    public static synchronized void stop(Context context) {
        if (!active && !menuShown && daemon == null && supervisor == null) return;
        active = false;
        menuShown = false;
        main.removeCallbacks(showMenu);
        stopDaemon();
        Context app = context.getApplicationContext();
        try {
            FloatAim.AimbotFOV(false);
        } catch (Throwable ignored) {
            // Native lib may not be loaded in this process state; stopping wins.
        }
        try {
            app.stopService(new Intent(app, FloatAim.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, FloatMenu.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, Overlay.class));
        } catch (Throwable ignored) {
        }
        pendingApp = null;
        Log.i(TAG, "Java floating mode stopped");
    }
}
