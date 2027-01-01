package com.xlox.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.util.Log;

import androidx.core.content.pm.PackageInfoCompat;

import net_62v.external.MetaActivityManager;
import net_62v.external.MetaApplicationInstaller;
import net_62v.external.MetaPackageManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipFile;

/**
 * Login helpers cloned into the virtual space, so the game never has
 * to leave the container for sign-in:
 *
 * <ul>
 *   <li><b>Facebook app login</b> — the real Facebook app (katana or
 *       lite) cloned from the device into the virtual space. The
 *       game's own FB SDK flow then runs against the cloned app and
 *       its {@code fbconnect} return is delivered by the engine,
 *       exactly like on a real device with Facebook installed.</li>
 *   <li><b>Web login</b> — the bundled Via browser APK cloned into
 *       the virtual space and used as a login helper for every web
 *       link the game opens. It is never registered as a host
 *       browser; host Chrome is never involved.</li>
 * </ul>
 *
 * All clone/install work runs on background threads (the engine
 * installer is not safe to call from the main thread) and results
 * are posted back on the main handler. Setup pre-clones both
 * helpers (see {@link #prepareLoginHelpers}); a stale clone whose
 * host app has since been updated is refreshed, missing free space
 * is reported before any uninstall/reinstall, and a watchdog fails
 * a hung clone with {@link Failure#TIMED_OUT} instead of leaving
 * the caller on an endless spinner. Nothing here logs URLs or
 * exception text that could carry login data — failures log the
 * attempt name and the exception's simple class name only.
 */
public final class GuestApps {
    private static final String TAG = "GuestApps";
    public static final String FACEBOOK = "com.facebook.katana";
    public static final String FACEBOOK_LITE = "com.facebook.lite";
    public static final String VIA = "mark.via.gp";
    private static final String VIA_ASSET = "via.apk";

    /** How long one clone may take before the watchdog reports TIMED_OUT. */
    private static final long FACEBOOK_TIMEOUT_MS = 120_000L;
    private static final long VIA_TIMEOUT_MS = 90_000L;
    /** Polling after an install attempt: the engine may finish asynchronously. */
    private static final int WAIT_ATTEMPTS = 10;
    private static final long WAIT_MS = 200L;
    /** Free-space headroom kept free after a clone (stats checks fail open). */
    private static final long SPACE_MARGIN = 32L * 1024L * 1024L;
    /** Smallest sensible free-space need for the bundled Via install. */
    private static final long VIA_MIN_BYTES = 8L * 1024L * 1024L;

    public enum Failure { NOT_ON_DEVICE, INSTALL_FAILED, NO_SPACE, TIMED_OUT }

    public interface Callback {
        void onReady();

        void onFailed(Failure failure);
    }

    private enum CloneResult { OK, NOT_ON_DEVICE, NO_SPACE, FAILED }

    // A cached pool, not a single thread: if one engine install hangs in
    // native/binder code the watchdog still frees the caller, and a retry
    // runs on a fresh thread instead of queueing behind the hung task
    // forever. Per-helper in-flight dedup below keeps at most one clone
    // per helper running at a time in normal operation.
    private static final ExecutorService WORKER = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "guest-app-prep");
        thread.setDaemon(true);
        return thread;
    });
    private static final ScheduledExecutorService WATCHDOG =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "guest-app-watchdog");
                thread.setDaemon(true);
                return thread;
            });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // In-flight clone bookkeeping. Every ensure* caller queues its
    // callback here; the first caller starts the worker, the rest are
    // answered by the same run, so setup plus a login tap can never
    // start two clones of the same helper. Run ids let a watchdog
    // timeout distinguish the run it fired for from a later retry.
    private static final Object PREP_LOCK = new Object();
    private static final List<Callback> FACEBOOK_WAITERS = new ArrayList<>();
    private static final List<Callback> VIA_WAITERS = new ArrayList<>();
    private static boolean facebookRunning;
    private static boolean viaRunning;
    private static Future<?> facebookFuture;
    private static Future<?> viaFuture;
    private static int facebookRun;
    private static int viaRun;

    private GuestApps() { }

    // ------------------------------------------------------------ queries

    /**
     * True when the package is cloned into the virtual space as a
     * complete, readable install: base APK present and non-empty,
     * every split present and readable, and — when the host install
     * is split — the clone carries splits too (a split-less clone of
     * a split host app is incomplete and crashes on start).
     */
    public static boolean isCloned(Context context, String packageName) {
        try {
            if (!MetaPackageManager.isInnerAppInstalled(packageName)) return false;
            ApplicationInfo guest = MetaPackageManager.getApplicationInfo(packageName);
            if (guest == null || guest.sourceDir == null) return false;
            File base = new File(guest.sourceDir);
            if (!base.isFile() || !base.canRead() || base.length() == 0) return false;
            if (guest.splitSourceDirs != null && guest.splitSourceDirs.length > 0) {
                for (String split : guest.splitSourceDirs) {
                    if (split == null) return false;
                    File splitFile = new File(split);
                    if (!splitFile.isFile() || !splitFile.canRead() || splitFile.length() == 0) {
                        return false;
                    }
                }
            } else {
                ApplicationInfo host = hostInfo(context, packageName);
                if (host != null && host.splitSourceDirs != null && host.splitSourceDirs.length > 0) {
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isHostInstalled(Context context, String packageName) {
        return hostInfo(context, packageName) != null;
    }

    private static ApplicationInfo hostInfo(Context context, String packageName) {
        try {
            return context.getPackageManager().getApplicationInfo(packageName, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** The cloned Facebook flavour ready in the virtual space, or null. */
    public static String clonedFacebook(Context context) {
        if (isCloned(context, FACEBOOK)) return FACEBOOK;
        if (isCloned(context, FACEBOOK_LITE)) return FACEBOOK_LITE;
        return null;
    }

    /**
     * True when a usable clone exists but the host app has since been
     * updated to a newer version: the clone should be refreshed
     * (uninstalled inside the virtual space and cloned again) rather
     * than trusted, because its splits may no longer match the host.
     */
    private static boolean isStaleClone(Context context, String packageName) {
        long hostVersion = hostVersionCode(context, packageName);
        if (hostVersion < 0) return false;
        PackageInfo guest;
        try {
            guest = MetaPackageManager.getPackageInfo(packageName);
        } catch (Throwable ignored) {
            return false;
        }
        return guest != null && PackageInfoCompat.getLongVersionCode(guest) < hostVersion;
    }

    /** Host versionCode for stale checks; -1 when the package is not installed. */
    private static long hostVersionCode(Context context, String packageName) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(packageName, 0);
            return info == null ? -1L : PackageInfoCompat.getLongVersionCode(info);
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    // ------------------------------------------------------------ cloning

    /**
     * Clones a host-installed app into the virtual space, splits and
     * all, refreshing an outdated clone when the host app has been
     * updated. Blocking: call from a background thread only.
     */
    public static boolean installFromHost(Context context, String packageName) {
        return cloneFromHost(context, packageName) == CloneResult.OK;
    }

    private static CloneResult cloneFromHost(Context context, String packageName) {
        try {
            ApplicationInfo info = hostInfo(context, packageName);
            if (info == null) return CloneResult.NOT_ON_DEVICE;
            boolean cloned = isCloned(context, packageName);
            if (cloned && !isStaleClone(context, packageName)) return CloneResult.OK;
            // Space is checked before anything is uninstalled: a failed
            // refresh must never leave the user with no clone at all.
            if (!hasSpaceFor(context, hostInstallSize(info))) {
                Log.w(TAG, "Not enough free space to clone " + packageName);
                return cloned ? CloneResult.OK : CloneResult.NO_SPACE;
            }
            if (cloned) {
                Log.i(TAG, "Host " + packageName + " is newer than its clone; refreshing");
                uninstallQuietly(packageName);
            }
            if (info.splitSourceDirs != null && info.splitSourceDirs.length > 0
                    && info.sourceDir != null) {
                File parent = new File(info.sourceDir).getParentFile();
                if (parent != null && parent.isDirectory() && parent.listFiles() != null) {
                    try {
                        MetaApplicationInstaller.installAppsByPath(parent.getAbsolutePath());
                    } catch (Throwable t) {
                        logAttempt(packageName, "installAppsByPath(parent)", t);
                    }
                }
                if (waitCloned(context, packageName)) return CloneResult.OK;
                File stage = stageSplits(context, packageName, info);
                if (stage != null) {
                    try {
                        MetaApplicationInstaller.installAppsByPath(stage.getAbsolutePath());
                    } catch (Throwable t) {
                        logAttempt(packageName, "installAppsByPath(staged)", t);
                    }
                    if (waitCloned(context, packageName)) return CloneResult.OK;
                }
            }
            if (info.sourceDir != null) {
                try {
                    MetaApplicationInstaller.installAppByPath(info.sourceDir);
                } catch (Throwable t) {
                    logAttempt(packageName, "installAppByPath(source)", t);
                }
                if (waitCloned(context, packageName)) return CloneResult.OK;
            }
            try {
                MetaApplicationInstaller.cloneApp(packageName);
            } catch (Throwable t) {
                logAttempt(packageName, "cloneApp", t);
            }
            if (waitCloned(context, packageName)) return CloneResult.OK;
            Log.w(TAG, "All clone attempts failed for " + packageName);
            return CloneResult.FAILED;
        } catch (Throwable t) {
            logAttempt(packageName, "cloneFromHost", t);
            return CloneResult.FAILED;
        }
    }

    /** Polls briefly after an install attempt; the engine may finish async. */
    private static boolean waitCloned(Context context, String packageName) {
        for (int attempt = 0; attempt < WAIT_ATTEMPTS; attempt++) {
            if (isCloned(context, packageName)) return true;
            if (Thread.currentThread().isInterrupted()) return false;
            try {
                Thread.sleep(WAIT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return isCloned(context, packageName);
    }

    /** Removes an inner copy (login helpers only — never the game). */
    private static void uninstallQuietly(String packageName) {
        try {
            MetaPackageManager.uninstallAppFully(packageName);
        } catch (Throwable t) {
            logAttempt(packageName, "uninstallAppFully", t);
        }
    }

    /** Total size of a host install (base + splits); missing files count 0. */
    private static long hostInstallSize(ApplicationInfo info) {
        long total = 0L;
        if (info.sourceDir != null) total += new File(info.sourceDir).length();
        if (info.splitSourceDirs != null) {
            for (String split : info.splitSourceDirs) {
                if (split != null) total += new File(split).length();
            }
        }
        return total;
    }

    /**
     * Best-effort free-space check on the loader's own volume (the
     * virtual space lives on the same storage). Fails open: when the
     * stats are unavailable the clone is attempted anyway.
     */
    private static boolean hasSpaceFor(Context context, long neededBytes) {
        try {
            long free = new StatFs(context.getFilesDir().getAbsolutePath()).getAvailableBytes();
            return free >= neededBytes + SPACE_MARGIN;
        } catch (Throwable t) {
            Log.w(TAG, "Free-space check unavailable (" + t.getClass().getSimpleName() + ")");
            return true;
        }
    }

    /** Stages split APKs (symlinks where possible) for the engine installer. */
    private static File stageSplits(Context context, String packageName, ApplicationInfo info) {
        File stageDir = new File(context.getFilesDir(), "split_stage/" + packageName);
        try {
            if (stageDir.exists()) {
                File[] old = stageDir.listFiles();
                if (old != null) {
                    for (File file : old) {
                        try { file.delete(); } catch (Throwable ignored) { }
                    }
                }
            } else {
                stageDir.mkdirs();
            }
            stageDir.setReadable(true, false);
            stageDir.setExecutable(true, false);
            List<String> paths = new ArrayList<>();
            paths.add(info.sourceDir);
            for (String split : info.splitSourceDirs) {
                if (split != null) paths.add(split);
            }
            List<File> staged = new ArrayList<>();
            for (String path : paths) {
                if (Thread.currentThread().isInterrupted()) return null;
                File source = new File(path);
                File target = new File(stageDir, source.getName());
                boolean linked = false;
                try {
                    android.system.Os.symlink(source.getAbsolutePath(), target.getAbsolutePath());
                    linked = true;
                } catch (Throwable ignored) { }
                if (!linked) {
                    try (FileInputStream in = new FileInputStream(source);
                         FileOutputStream out = new FileOutputStream(target)) {
                        byte[] buffer = new byte[131072];
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            if (Thread.currentThread().isInterrupted()) {
                                throw new IOException("interrupted");
                            }
                            out.write(buffer, 0, read);
                        }
                        out.flush();
                    }
                    target.setReadable(true, false);
                }
                staged.add(target);
            }
            // A staged split that did not materialise must fail the whole
            // staging: installing a partial split set yields a broken clone.
            for (File target : staged) {
                if (!target.exists() || target.length() == 0) {
                    Log.w(TAG, "Staged split missing for " + packageName);
                    return null;
                }
            }
            return stageDir;
        } catch (Throwable t) {
            logAttempt(packageName, "stageSplits", t);
            return null;
        }
    }

    // ------------------------------------------------------------ Via helper

    /**
     * Makes the bundled Via login helper available in the virtual
     * space: clones a host-installed Via when present, otherwise
     * installs the APK bundled with the loader; when the host clone
     * fails the bundled copy is tried as well. Blocking: call from a
     * background thread only.
     */
    public static boolean installBundledVia(Context context) {
        return installVia(context) == null;
    }

    /** @return null on success, otherwise the failure to report. */
    private static Failure installVia(Context context) {
        try {
            if (isCloned(context, VIA) && !isStaleClone(context, VIA)) return null;
            if (isHostInstalled(context, VIA)) {
                CloneResult result = cloneFromHost(context, VIA);
                if (result == CloneResult.OK) return null;
                Log.w(TAG, "Host Via clone unavailable (" + result + "); trying bundled Via");
                if (result == CloneResult.NO_SPACE) return Failure.NO_SPACE;
            }
            if (!hasSpaceFor(context, VIA_MIN_BYTES)) {
                Log.w(TAG, "Not enough free space for the Via helper");
                return Failure.NO_SPACE;
            }
            File apk = extractViaAsset(context, false);
            if (apk == null) return Failure.INSTALL_FAILED;
            if (installViaApk(context, apk)) return null;
            // A bad extraction (interrupted first copy, damaged file)
            // must not fail forever: drop it, extract fresh, retry once.
            Log.w(TAG, "Bundled Via install failed; re-extracting and retrying once");
            deleteQuietly(apk);
            File fresh = extractViaAsset(context, true);
            if (fresh != null && installViaApk(context, fresh)) return null;
            return Failure.INSTALL_FAILED;
        } catch (Throwable t) {
            logAttempt(VIA, "installVia", t);
            return Failure.INSTALL_FAILED;
        }
    }

    private static boolean installViaApk(Context context, File apk) {
        try {
            MetaApplicationInstaller.installAppByPath(apk.getAbsolutePath());
        } catch (Throwable t) {
            logAttempt(VIA, "installAppByPath(bundled)", t);
        }
        return waitCloned(context, VIA);
    }

    /**
     * The bundled Via APK on disk, verified before use: an existing
     * file is reused only when it is a readable ZIP carrying a
     * manifest; otherwise it is extracted to a temp file, synced,
     * verified and only then renamed into place, so an interrupted
     * copy can never be mistaken for the real helper.
     */
    private static File extractViaAsset(Context context, boolean forceFresh) {
        try {
            File dir = new File(context.getFilesDir(), "login-helper");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "via.apk");
            if (!forceFresh && verifyApk(out)) return out;
            File temp = new File(dir, "via.apk.tmp");
            deleteQuietly(temp);
            long copied = 0L;
            try (InputStream in = context.getAssets().open(VIA_ASSET);
                 OutputStream os = new FileOutputStream(temp)) {
                byte[] buffer = new byte[131072];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new IOException("interrupted");
                    }
                    os.write(buffer, 0, read);
                    copied += read;
                }
                os.flush();
                try {
                    ((FileOutputStream) os).getFD().sync();
                } catch (IOException ignored) {
                    // Best effort durability.
                }
            } catch (IOException e) {
                deleteQuietly(temp);
                logAttempt(VIA, "extractViaAsset", e);
                return null;
            }
            if (copied == 0 || !verifyApk(temp)) {
                Log.w(TAG, "Extracted Via asset failed verification");
                deleteQuietly(temp);
                return null;
            }
            deleteQuietly(out);
            if (!temp.renameTo(out)) {
                Log.w(TAG, "Could not move the extracted Via asset into place");
                deleteQuietly(temp);
                return null;
            }
            out.setReadable(true, false);
            return verifyApk(out) ? out : null;
        } catch (Throwable t) {
            logAttempt(VIA, "extractViaAsset", t);
            return null;
        }
    }

    /** True for a non-trivial readable ZIP (APK) with a manifest entry. */
    private static boolean verifyApk(File apk) {
        if (apk == null || !apk.isFile() || !apk.canRead() || apk.length() < 4096L) return false;
        ZipFile zip = null;
        try {
            zip = new ZipFile(apk);
            return zip.getEntry("AndroidManifest.xml") != null;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (zip != null) {
                try { zip.close(); } catch (Throwable ignored) { }
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Log.w(TAG, "Could not delete " + file.getName());
        }
    }

    // ------------------------------------------------------------ ensure*

    /**
     * Setup-time pre-clone: clones Facebook and the Via helper into
     * the virtual space (refreshing stale copies) so the first
     * in-game login attempt already works — no clone-then-retry
     * inside the game. Runs the real readiness check on a worker
     * every time; the remembered flags are only a record of the
     * last outcome, never a reason to skip verification (the
     * virtual space can be cleared behind the loader's back).
     * Silent and idempotent: failures stay quiet here and are
     * retried on the next setup pass or login attempt. Safe to call
     * on every home start; concurrent calls share one clone run.
     */
    public static void prepareLoginHelpers(Context context) {
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(
                "guest_login_helpers", Context.MODE_PRIVATE);
        ensureFacebook(app, new Callback() {
            @Override
            public void onReady() {
                prefs.edit().putBoolean("facebook_ready", true).apply();
                Log.i(TAG, "Facebook login helper ready");
            }

            @Override
            public void onFailed(Failure failure) {
                prefs.edit().putBoolean("facebook_ready", false).apply();
                Log.w(TAG, "Facebook pre-clone deferred (" + failure + ")");
            }
        });
        ensureVia(app, new Callback() {
            @Override
            public void onReady() {
                prefs.edit().putBoolean("via_ready", true).apply();
                Log.i(TAG, "Via login helper ready");
            }

            @Override
            public void onFailed(Failure failure) {
                prefs.edit().putBoolean("via_ready", false).apply();
                Log.w(TAG, "Via pre-clone deferred (" + failure + ")");
            }
        });
    }

    /** Ensures a cloned Facebook app is ready; result arrives on the main thread. */
    public static void ensureFacebook(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        int run;
        synchronized (PREP_LOCK) {
            if (callback != null) FACEBOOK_WAITERS.add(callback);
            if (facebookRunning) return;
            facebookRunning = true;
            run = ++facebookRun;
        }
        Future<?> future;
        try {
            future = WORKER.submit(() -> {
                Failure failure;
                try {
                    failure = prepareFacebook(app);
                } catch (Throwable t) {
                    logAttempt(FACEBOOK, "prepareFacebook", t);
                    failure = Failure.INSTALL_FAILED;
                }
                complete(FACEBOOK_WAITERS, true, run, failure);
            });
        } catch (Throwable t) {
            complete(FACEBOOK_WAITERS, true, run, Failure.INSTALL_FAILED);
            return;
        }
        synchronized (PREP_LOCK) {
            if (facebookRunning && facebookRun == run) facebookFuture = future;
        }
        scheduleTimeout(true, run);
    }

    /** Ensures the Via web login helper is cloned; result arrives on the main thread. */
    public static void ensureVia(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        int run;
        synchronized (PREP_LOCK) {
            if (callback != null) VIA_WAITERS.add(callback);
            if (viaRunning) return;
            viaRunning = true;
            run = ++viaRun;
        }
        Future<?> future;
        try {
            future = WORKER.submit(() -> {
                Failure failure;
                try {
                    failure = installVia(app);
                } catch (Throwable t) {
                    logAttempt(VIA, "prepareVia", t);
                    failure = Failure.INSTALL_FAILED;
                }
                complete(VIA_WAITERS, false, run, failure);
            });
        } catch (Throwable t) {
            complete(VIA_WAITERS, false, run, Failure.INSTALL_FAILED);
            return;
        }
        synchronized (PREP_LOCK) {
            if (viaRunning && viaRun == run) viaFuture = future;
        }
        scheduleTimeout(false, run);
    }

    /** @return null when a usable Facebook clone is (now) present. */
    private static Failure prepareFacebook(Context context) {
        String cloned = clonedFacebook(context);
        if (cloned != null && !isStaleClone(context, cloned)) return null;
        if (isHostInstalled(context, FACEBOOK)) {
            return mapCloneResult(cloneFromHost(context, FACEBOOK));
        }
        if (isHostInstalled(context, FACEBOOK_LITE)) {
            return mapCloneResult(cloneFromHost(context, FACEBOOK_LITE));
        }
        // A stale clone whose host app has vanished is still the best
        // available login path; report ready rather than no-device.
        if (cloned != null) return null;
        return Failure.NOT_ON_DEVICE;
    }

    private static Failure mapCloneResult(CloneResult result) {
        switch (result) {
            case OK:
                return null;
            case NOT_ON_DEVICE:
                return Failure.NOT_ON_DEVICE;
            case NO_SPACE:
                return Failure.NO_SPACE;
            default:
                return Failure.INSTALL_FAILED;
        }
    }

    private static void scheduleTimeout(boolean facebook, int run) {
        try {
            WATCHDOG.schedule(() -> timeoutRun(facebook, run),
                    facebook ? FACEBOOK_TIMEOUT_MS : VIA_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (Throwable ignored) {
            // The worker result still arrives without the watchdog.
        }
    }

    private static void timeoutRun(boolean facebook, int run) {
        List<Callback> waiters;
        Future<?> future;
        synchronized (PREP_LOCK) {
            if (facebook) {
                if (!facebookRunning || facebookRun != run) return;
                facebookRunning = false;
                future = facebookFuture;
                facebookFuture = null;
                waiters = new ArrayList<>(FACEBOOK_WAITERS);
                FACEBOOK_WAITERS.clear();
                Log.w(TAG, "Facebook clone timed out");
            } else {
                if (!viaRunning || viaRun != run) return;
                viaRunning = false;
                future = viaFuture;
                viaFuture = null;
                waiters = new ArrayList<>(VIA_WAITERS);
                VIA_WAITERS.clear();
                Log.w(TAG, "Via clone timed out");
            }
        }
        if (future != null) future.cancel(true);
        postAll(waiters, Failure.TIMED_OUT);
    }

    private static void complete(List<Callback> waiterList, boolean facebook, int run, Failure failure) {
        List<Callback> waiters;
        synchronized (PREP_LOCK) {
            if (facebook) {
                if (!facebookRunning || facebookRun != run) return;
                facebookRunning = false;
                facebookFuture = null;
            } else {
                if (!viaRunning || viaRun != run) return;
                viaRunning = false;
                viaFuture = null;
            }
            waiters = new ArrayList<>(waiterList);
            waiterList.clear();
        }
        postAll(waiters, failure);
    }

    private static void postAll(List<Callback> waiters, Failure failure) {
        MAIN.post(() -> {
            for (Callback waiter : waiters) {
                try {
                    if (failure == null) waiter.onReady();
                    else waiter.onFailed(failure);
                } catch (Throwable t) {
                    // One caller's broken callback must not starve the rest.
                    Log.w(TAG, "Login-helper callback failed (" + t.getClass().getSimpleName() + ")");
                }
            }
        });
    }

    /** Launches a cloned guest app inside the virtual space. */
    public static boolean launchGuestApp(Context context, String packageName) {
        try {
            MetaActivityManager.launchAppWithSplash(context, packageName);
            return true;
        } catch (Throwable t) {
            logAttempt(packageName, "launchAppWithSplash", t);
            try {
                MetaActivityManager.launchApp(packageName);
                return true;
            } catch (Throwable fallback) {
                logAttempt(packageName, "launchApp", fallback);
                return false;
            }
        }
    }

    /** Opens a web link in the cloned Via helper, inside the virtual space. */
    public static boolean openLinkInVia(Context context, String url) {
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .setPackage(VIA)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ActivityInfo info = null;
            try {
                info = MetaPackageManager.resolveActivityInfo(view);
            } catch (Throwable t) {
                logAttempt(VIA, "resolveActivityInfo", t);
            }
            if (info != null && VIA.equals(info.packageName) && info.enabled && info.name != null) {
                view.setComponent(new ComponentName(info.packageName, info.name));
            }
            MetaActivityManager.launchIntent(view, GameLoginRouter.USER);
            return true;
        } catch (Throwable t) {
            logAttempt(VIA, "openLinkInVia", t);
            return false;
        }
    }

    private static void logAttempt(String packageName, String attempt, Throwable t) {
        Log.w(TAG, "Attempt failed (" + attempt + ") for " + packageName
                + (t == null ? "" : ": " + t.getClass().getSimpleName()));
    }
}
