// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.featurestic.mundo.engine.ActivityManagerProxy;
import com.featurestic.mundo.engine.PackageState;
import com.featurestic.mundo.auth.GuestRuntimeState;
import com.featurestic.mundo.manifest.MundoStubActivity;
import com.featurestic.mundo.supervisor.MundoKeepAliveService;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Public facade of the extracted virtual-app engine.
 *
 * The engine keeps a per-user registry of "virtual" applications. A virtual
 * application is either zero-copy linked to the copy already installed on the
 * phone (same APK, sandboxed data dir) or registered from an arbitrary APK path.
 * Launching it starts one of eight proxy activities hosted in this app's
 * process space; the proxy bootstraps the target APK's ClassLoader,
 * Application, Resources and Instrumentation before the real Activity runs.
 */
public final class MundoEngine {

    // Intent extras shared with the stub activity / instrumentation.
    public static final String EXTRA_TARGET_PKG = "mundo_target_pkg";
    public static final String EXTRA_SOURCE_DIR = "mundo_source_dir";
    public static final String EXTRA_NATIVE_LIB_DIR = "mundo_native_lib_dir";
    public static final String EXTRA_USER_ID = "mundo_user_id";
    public static final String EXTRA_REAL_INTENT = "mundo_real_intent";
    public static final String EXTRA_PRELOAD_ONLY = "mundo_preload_only";
    public static final String EXTRA_FINAL_STUB = "mundo_final_stub";
    /** Marks a stub launch that should instantiate the guest activity directly. */
    public static final String EXTRA_GUEST_LAUNCH = "mundo_guest_launch";

    public static final int STUB_COUNT = 8;

    private static final String PREFS = "featurestic_mundo_registry";
    private static final String KEY_INSTALLED = "installed_packages";
    private static final String TAG = "MundoEngine";

    /**
     * Shared storage root used by virtual apps for their OBB and external
     * data: {@code /storage/emulated/0/SdCard/Android/obb/<pkg>} and
     * {@code /storage/emulated/0/SdCard/Android/data/<pkg>}.
     */
    public static final String EXTERNAL_SDCARD_DIR_NAME = "SdCard";

    private static volatile Context sHostContext;
    private static volatile String sBoundHostPackage = "";
    private static volatile String sExternalRootDirectory = "";
    private static volatile String sActivePackage = "";
    private static volatile File sRealExternalStorageDirectory;

    private static final ConcurrentHashMap<String, VirtualAppRecord> sApps = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, InvocationHandler> sServiceInterpreters = new ConcurrentHashMap<>();
    private static volatile int sInterpreterGeneration;
    private static final List<Object> sCallbacks = Collections.synchronizedList(new ArrayList<>());
    private static final List<GuestActivityRef> sGuestActivities =
            Collections.synchronizedList(new ArrayList<GuestActivityRef>());

    private static final class GuestActivityRef {
        final WeakReference<Activity> activity;
        final String packageName;

        GuestActivityRef(Activity activity, String packageName) {
            this.activity = new WeakReference<>(activity);
            this.packageName = packageName;
        }
    }

    private MundoEngine() {
    }

    /** Immutable description of one virtualized application. */
    public static final class VirtualAppRecord {
        public final String packageName;
        public final String sourceDir;
        public final String nativeLibDir;
        public final int userId;
        public final boolean hostLinked;

        public VirtualAppRecord(String packageName, String sourceDir, String nativeLibDir,
                                int userId, boolean hostLinked) {
            this.packageName = packageName;
            this.sourceDir = sourceDir;
            this.nativeLibDir = nativeLibDir;
            this.userId = userId;
            this.hostLinked = hostLinked;
        }
    }

    /** Called from Application.attachBaseContext(). */
    public static void attachBaseContext(Context context) {
        ensureDefaultExternalRoot();
        if (context == null) {
            return;
        }
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        sHostContext = context;
        GameNetworkOptimizer.init(context);
        registerTrimCallbacks(context);
        installCrashRecorder(context);
        SharedPreferences sp = context.getSharedPreferences(PREFS, 0);
        String installed = sp.getString(KEY_INSTALLED, "");
        if (installed.isEmpty()) {
            return;
        }
        for (String entry : installed.split(",")) {
            String[] parts = entry.split(":", 2);
            if (parts.length != 2) {
                continue;
            }
            try {
                cloneOrLinkHostApp(parts[1], Integer.parseInt(parts[0]));
            } catch (Throwable ignored) {
            }
        }
    }

    private static volatile boolean sTrimRegistered;
    private static volatile boolean sCrashRecorderInstalled;

    /**
     * Forwards the host process memory-trim signal to the guest Application
     * so the in-process guest releases caches like a normal app instead of
     * being surprise-killed under memory pressure.
     */
    private static void registerTrimCallbacks(Context context) {
        if (context == null || sTrimRegistered) {
            return;
        }
        sTrimRegistered = true;
        try {
            context.registerComponentCallbacks(new ComponentCallbacks2() {
                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                }

                @Override
                public void onLowMemory() {
                    forwardTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
                }

                @Override
                public void onTrimMemory(int level) {
                    forwardTrimMemory(level);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void forwardTrimMemory(int level) {
        try {
            boolean guestAlive;
            synchronized (sGuestActivities) {
                guestAlive = !sGuestActivities.isEmpty();
            }
            Application guest = GuestRuntimeState.guestApplication;
            if (guestAlive && guest != null) {
                guest.onTrimMemory(level);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Records the last uncaught Java exception (exception classes and stack
     * frames only — never messages, which can embed intent data) to
     * {@code mundo_last_crash.txt} in the host external files dir, then
     * chains to the previous handler. Lets a phone-only fix cycle see what
     * actually crashed without logcat.
     */
    private static void installCrashRecorder(final Context context) {
        if (context == null || sCrashRecorderInstalled) {
            return;
        }
        sCrashRecorderInstalled = true;
        final Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable error) {
                try {
                    writeCrashReport(context, thread, error);
                } catch (Throwable ignored) {
                }
                if (previous != null) {
                    previous.uncaughtException(thread, error);
                }
            }
        });
    }

    private static void writeCrashReport(Context context, Thread thread, Throwable error) {
        StringBuilder out = new StringBuilder();
        out.append("time=").append(new java.util.Date(System.currentTimeMillis())).append('\n');
        out.append("thread=").append(thread != null ? thread.getName() : "?").append('\n');
        out.append("guest=").append(PackageState.guestPackage).append('\n');
        out.append("active=").append(sActivePackage).append('\n');
        out.append("display=").append(MundoDisplayProfile.describe()).append('\n');
        out.append("nativeLoaded=").append(MundoNative.isLoaded())
                .append(" vfsHooksInstalled=").append(MundoNative.isVfsHooksInstalled())
                .append('\n');
        StringBuilder chain = new StringBuilder();
        int depth = 0;
        for (Throwable cause = error; cause != null && depth < 3;
             cause = cause.getCause(), depth++) {
            chain.append(cause.getClass().getName());
            StackTraceElement[] frames = cause.getStackTrace();
            int shown = 0;
            for (StackTraceElement frame : frames) {
                if (shown++ >= 6) {
                    break;
                }
                chain.append(" at ").append(frame.getClassName())
                        .append('.').append(frame.getMethodName())
                        .append(':').append(frame.getLineNumber());
            }
            chain.append(" <= ");
        }
        out.append("error=").append(chain).append('\n');
        File dir = null;
        try {
            dir = context.getExternalFilesDir(null);
        } catch (Throwable ignored) {
        }
        if (dir == null) {
            dir = context.getFilesDir();
        }
        if (dir == null) {
            return;
        }
        File file = new File(dir, "mundo_last_crash.txt");
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(out.toString());
            writer.flush();
        } catch (Throwable ignored) {
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /**
     * Links an already-installed host package into a virtual user profile.
     * Parameters are copied into the sandbox registry; the APK itself is not
     * duplicated (zero-copy install).
     */
    public static boolean cloneOrLinkHostApp(String packageName, int userId) {
        Context context = sHostContext;
        if (context == null || !isValidPackageName(packageName)) {
            return false;
        }
        String pkg = packageName.trim();
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(pkg, 0);
            ApplicationInfo ai = info != null ? info.applicationInfo : null;
            if (ai == null) {
                return false;
            }
            sApps.put(key(pkg, userId), new VirtualAppRecord(pkg, ai.publicSourceDir,
                    ai.nativeLibraryDir, userId, true));
            persistRecord(pkg, userId);
            ensureSandboxDataDir(pkg, userId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Registers an APK from an arbitrary file path as a virtual app user. */
    public static boolean registerApkPath(String apkPath, int userId) {
        Context context = sHostContext;
        if (context == null || apkPath == null || apkPath.trim().isEmpty()) {
            return false;
        }
        File file = new File(apkPath.trim());
        if (!file.isFile()) {
            return false;
        }
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageArchiveInfo(file.getAbsolutePath(), 0);
            if (info == null || !isValidPackageName(info.packageName)) {
                return false;
            }
            String pkg = info.packageName;
            sApps.put(key(pkg, userId), new VirtualAppRecord(pkg, file.getAbsolutePath(),
                    "", userId, false));
            persistRecord(pkg, userId);
            ensureSandboxDataDir(pkg, userId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Launches a virtual app using its system launch intent. */
    public static boolean launchVirtualApp(Context context, String packageName, int userId) {
        return launchVirtualApp(context, packageName, userId, null);
    }

    /**
     * Launches a virtual app with an explicit launch Intent. Useful for APKs
     * registered by path that are not known to the host PackageManager.
     */
    public static boolean launchVirtualApp(Context context, String packageName, int userId,
                                           Intent realIntent) {
        if (context == null) {
            context = sHostContext;
        }
        if (context == null || !isValidPackageName(packageName)) {
            return false;
        }
        if (!sBoundHostPackage.isEmpty() && !sBoundHostPackage.equals(context.getPackageName())) {
            return false;
        }
        String pkg = packageName.trim();
        sActivePackage = pkg;
        if (!isAppInstalled(pkg, userId)) {
            cloneOrLinkHostApp(pkg, userId);
        }
        VirtualAppRecord record = sApps.get(key(pkg, userId));
        if (record == null) {
            return false;
        }
        prepareGuestObbAsync(pkg);
        try {
            Intent launch = realIntent;
            if (launch == null) {
                launch = context.getPackageManager().getLaunchIntentForPackage(pkg);
            }
            int slot = Math.abs(pkg.hashCode()) % STUB_COUNT;
            Class<?> stub = Class.forName(
                    "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
            Intent intent = new Intent(context, stub);
            intent.putExtra(EXTRA_TARGET_PKG, pkg);
            intent.putExtra(EXTRA_SOURCE_DIR, record.sourceDir);
            intent.putExtra(EXTRA_NATIVE_LIB_DIR, record.nativeLibDir);
            intent.putExtra(EXTRA_USER_ID, userId);
            if (launch != null) {
                intent.putExtra(EXTRA_REAL_INTENT, launch);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            MundoKeepAliveService.start(context);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isAppInstalled(String packageName, int userId) {
        return packageName != null && sApps.containsKey(key(packageName.trim(), userId));
    }

    public static VirtualAppRecord getAppRecord(String packageName, int userId) {
        return packageName == null ? null : sApps.get(key(packageName.trim(), userId));
    }

    /** Returns all registered virtual apps, sorted by package name then user. */
    public static List<VirtualAppRecord> listVirtualApps() {
        List<VirtualAppRecord> list = new ArrayList<>(sApps.values());
        Collections.sort(list, new java.util.Comparator<VirtualAppRecord>() {
            @Override
            public int compare(VirtualAppRecord a, VirtualAppRecord b) {
                int cmp = a.packageName.compareTo(b.packageName);
                return cmp != 0 ? cmp : Integer.compare(a.userId, b.userId);
            }
        });
        return list;
    }

    /** Removes a virtual app from the registry and its persisted list. */
    public static void unregisterApp(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return;
        }
        String pkg = packageName.trim();
        sApps.remove(key(pkg, userId));
        removePersistedRecord(pkg, userId);
    }

    /** Sandbox data directory for a virtual app: files/mundo_sandbox/user_N/pkg. */
    public static File obtainAppDataDir(String packageName, int userId) {
        Context context = sHostContext;
        File base = context != null
                ? new File(context.getFilesDir(), "mundo_sandbox")
                : new File("/data/local/tmp/mundo_sandbox");
        return new File(base, "user_" + userId + "/" + safePathSegment(packageName));
    }

    /**
     * Guest external data dir, located under the HOST app's own external
     * files dir ({@code Android/data/<host>/files/mundo_external/user_N/<guest>})
     * so Android Settings counts it as the host's "Data" usage and the
     * system Clear-data button becomes enabled/functional for clone data.
     * (Previously under the plain shared {@code SdCard/} folder, which
     * Settings does not account to any app: Data showed 0.00 B.)
     */
    public static File obtainAppExternalStorageDir(String packageName, int userId) {
        String pkg = safePathSegment(packageName);
        // NOTE: guest-shaped SdCard path is required. Relocating this under
        // the host's counted external dir (Android/data/<host>/.../mundo_
        // external/...) made com.tencent.ig self-terminate at SplashActivity
        // (it validates the external path shape; no crash, just signalled
        // process death), while BGMI was unaffected. Games opening wins
        // over Settings accounting here.
        String root = getExternalRootDirectory();
        if (!root.isEmpty()) {
            return new File(new File(root), "Android/data/" + pkg);
        }
        File real = getRealExternalStorageDirectory();
        return new File(real != null ? real : new File("/storage/emulated/0"), "Android/data/" + pkg);
    }

    /** OBB directory for a virtual app: the host's own OBB dir + /<guest>. */
    public static File obtainAppObbDir(String packageName) {
        String pkg = safePathSegment(packageName);
        String root = getExternalRootDirectory();
        if (!root.isEmpty()) {
            return new File(new File(root), "Android/obb/" + pkg);
        }
        File real = getRealExternalStorageDirectory();
        return new File(real != null ? real : new File("/storage/emulated/0"), "Android/obb/" + pkg);
    }

    // Cached: Context.getObbDir()/getExternalFilesDir() create dirs on disk,
    // which would recurse through the native hooks when called from inside
    // NativeCore.redirectPath. Resolve once (guard flag breaks re-entry).
    private static volatile File sHostObbDirCache;
    private static volatile File sHostExternalFilesCache;
    private static volatile boolean sResolvingHostDirs;

    private static File hostObbDir() {
        File cached = sHostObbDirCache;
        if (cached != null || sResolvingHostDirs) {
            return cached;
        }
        sResolvingHostDirs = true;
        try {
            Context c = sHostContext;
            File d = c != null ? c.getObbDir() : null;
            if (d != null) {
                sHostObbDirCache = d;
            }
            return d;
        } catch (Throwable t) {
            return null;
        } finally {
            sResolvingHostDirs = false;
        }
    }

    private static File hostExternalFilesDir() {
        File cached = sHostExternalFilesCache;
        if (cached != null || sResolvingHostDirs) {
            return cached;
        }
        sResolvingHostDirs = true;
        try {
            Context c = sHostContext;
            File d = c != null ? c.getExternalFilesDir(null) : null;
            if (d != null) {
                sHostExternalFilesCache = d;
            }
            return d;
        } catch (Throwable t) {
            return null;
        } finally {
            sResolvingHostDirs = false;
        }
    }

    /** Legacy plain-shared-storage locations (migration sources only). */
    private static File legacySdCardDataDir(String pkg) {
        File real = getRealExternalStorageDirectory();
        if (real == null) {
            return null;
        }
        return new File(new File(real, EXTERNAL_SDCARD_DIR_NAME),
                "Android/data/" + safePathSegment(pkg));
    }

    private static File legacySdCardObbDir(String pkg) {
        File real = getRealExternalStorageDirectory();
        if (real == null) {
            return null;
        }
        return new File(new File(real, EXTERNAL_SDCARD_DIR_NAME),
                "Android/obb/" + safePathSegment(pkg));
    }

    /**
     * One-time migration of guest external DATA from the legacy plain
     * SdCard folder into the host-counted external files dir. Synchronous
     * (small: ~130 MB) and runs before the guest starts; no-op afterwards.
     */
    public static void migrateLegacyExternalData(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return;
        }
        String pkg = packageName.trim();
        File dest = obtainAppExternalStorageDir(pkg, userId);
        File src = legacySdCardDataDir(pkg);
        if (src == null || dest == null || samePath(src, dest)) {
            return;
        }
        try {
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(true);
            if (!src.exists() || !hasAnyFile(src, 4) || hasAnyFile(dest, 4)) {
                return;
            }
            long srcBytes = dirSizeBytes(src);
            Log.i(TAG, "Migrating legacy SdCard data " + src.getAbsolutePath()
                    + " -> " + dest.getAbsolutePath() + " bytes=" + srcBytes);
            int[] stats = new int[2];
            copyDirectoryRecursive(src, dest, stats);
            Log.i(TAG, "Legacy data migration done files=" + stats[0]
                    + " failures=" + stats[1] + " pkg=" + pkg);
        } catch (Throwable t) {
            Log.w(TAG, "Legacy data migration failed pkg=" + pkg, t);
        } finally {
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(false);
        }
    }

    /**
     * Removes the orphaned nested tree an older build accidentally created
     * inside the host OBB dir ({@code <hostObb>/Android/...}, several GB of
     * duplicate OBB/data copies counted by Settings as "Apps"). Async.
     */
    public static void cleanupOrphanHostObbTree() {
        try {
            final File hostObb = hostObbDir();
            if (hostObb == null) {
                return;
            }
            final File orphan = new File(hostObb, "Android");
            if (!orphan.exists()) {
                return;
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // Deferred: deleting several GB during launch contends
                    // with game loading on low-end storage. The orphan is
                    // harmless for a few seconds, and cleanup retries on
                    // the next launch if the process dies first.
                    try {
                        Thread.sleep(5000L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    int failures = 0;
                    try {
                        com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(true);
                        failures = deleteRecursively(orphan);
                    } finally {
                        com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(false);
                    }
                    Log.i(TAG, "Cleaned orphan host-obb nested tree failures="
                            + failures + " path=" + orphan.getAbsolutePath());
                }
            }, "mundo-obb-cleanup").start();
        } catch (Throwable t) {
            Log.w(TAG, "Orphan host-obb cleanup check failed", t);
        }
    }

    private static boolean samePath(File a, File b) {
        return a != null && b != null
                && a.getAbsolutePath().equals(b.getAbsolutePath());
    }

    private static boolean hasAnyFile(File dir, int depth) {
        if (dir == null || depth < 0) {
            return false;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return false;
        }
        for (File child : children) {
            if (child.isFile()) {
                return true;
            }
            if (child.isDirectory() && hasAnyFile(child, depth - 1)) {
                return true;
            }
        }
        return false;
    }

    private static long dirSizeBytes(File file) {
        if (file == null) {
            return 0;
        }
        if (file.isFile()) {
            return file.length();
        }
        long total = 0;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                total += dirSizeBytes(child);
            }
        }
        return total;
    }

    private static void copyDirectoryRecursive(File src, File dest, int[] stats) {
        if (src.isDirectory()) {
            dest.mkdirs();
            File[] children = src.listFiles();
            if (children != null) {
                for (File child : children) {
                    copyDirectoryRecursive(child, new File(dest, child.getName()), stats);
                }
            }
            return;
        }
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dest);
            byte[] buf = new byte[1 << 20];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
            stats[0]++;
            if (dest.length() != src.length()) {
                stats[1]++;
                dest.delete();
            }
        } catch (Throwable t) {
            stats[1]++;
            Log.w(TAG, "copy failed: " + src.getAbsolutePath() + " -> " + dest.getAbsolutePath(), t);
            if (dest.exists()) {
                dest.delete();
            }
        } finally {
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Prepares the shared-storage directories for a virtual app:
     * {@code <root>/Android/obb/<pkg>} and {@code <root>/Android/data/<pkg>}.
     */
    public static void ensureAppExternalSandboxDirs(String packageName, int userId) {
        obtainAppObbDir(packageName).mkdirs();
        File dataDir = obtainAppExternalStorageDir(packageName, userId);
        new File(dataDir, "files").mkdirs();
        new File(dataDir, "files/Download").mkdirs();
        new File(dataDir, "cache").mkdirs();
    }

    public static void ensureSandboxDataDir(String packageName, int userId) {
        File dataDir = obtainAppDataDir(packageName, userId);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        String[] subDirs = {"databases", "files", "cache", "shared_prefs", "no_backup", "code_cache"};
        for (String name : subDirs) {
            File child = new File(dataDir, name);
            if (!child.exists()) {
                child.mkdirs();
            }
        }
    }

    /** Clears a virtual app's sandbox internal data and mapped external data. */
    public static boolean clearAppData(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return false;
        }
        String pkg = packageName.trim();
        forceStopApp(pkg, userId);
        int failures = 0;
        try {
            // Host-side deletion of the real SdCard dirs must not be redirected.
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(true);
            failures += deleteRecursively(obtainAppDataDir(pkg, userId));
            failures += deleteRecursively(obtainAppExternalStorageDir(pkg, userId));
        } finally {
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(false);
        }
        boolean internalGone = !obtainAppDataDir(pkg, userId).exists();
        boolean externalGone = !obtainAppExternalStorageDir(pkg, userId).exists();
        Log.i(TAG, "clearAppData " + pkg + " failures=" + failures
                + " internalGone=" + internalGone + " externalGone=" + externalGone
                + " externalDir=" + obtainAppExternalStorageDir(pkg, userId));
        ensureSandboxDataDir(pkg, userId);
        ensureAppExternalSandboxDirs(pkg, userId);
        return failures == 0 && internalGone && externalGone;
    }

    /** Unregisters a virtual app and deletes its sandbox/external data (OBB kept). */
    public static boolean uninstallVirtualApp(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return false;
        }
        String pkg = packageName.trim();
        forceStopApp(pkg, userId);
        boolean existed = isAppInstalled(pkg, userId);
        unregisterApp(pkg, userId);
        int failures = 0;
        try {
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(true);
            failures += deleteRecursively(obtainAppDataDir(pkg, userId));
            failures += deleteRecursively(obtainAppExternalStorageDir(pkg, userId));
        } finally {
            com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(false);
        }
        Log.i(TAG, "uninstallVirtualApp " + pkg + " existed=" + existed
                + " failures=" + failures + " (OBB kept)");
        return existed;
    }

    public static void removeAppUserData(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return;
        }
        clearAppData(packageName, userId);
    }

    /** Tracks guest activities so Force Stop can finish them. */
    public static void registerGuestActivity(Activity activity, String packageName) {
        if (activity == null || packageName == null || packageName.isEmpty()) {
            return;
        }
        synchronized (sGuestActivities) {
            Iterator<GuestActivityRef> it = sGuestActivities.iterator();
            while (it.hasNext()) {
                GuestActivityRef ref = it.next();
                Activity existing = ref.activity.get();
                if (existing == null) {
                    it.remove();
                } else if (existing == activity) {
                    return;
                }
            }
            sGuestActivities.add(new GuestActivityRef(activity, packageName));
        }
    }

    public static void unregisterGuestActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        synchronized (sGuestActivities) {
            Iterator<GuestActivityRef> it = sGuestActivities.iterator();
            while (it.hasNext()) {
                GuestActivityRef ref = it.next();
                Activity existing = ref.activity.get();
                if (existing == null || existing == activity) {
                    it.remove();
                }
            }
        }
        // Only stop the keep-alive when no virtual session is active.
        // Activity-list emptiness alone races with normal transitions
        // (splash -> lobby, recreations) and left the game unprotected
        // in the background, where the system then killed the process.
        if (sGuestActivities.isEmpty()
                && (sActivePackage == null || sActivePackage.isEmpty())) {
            MundoKeepAliveService.stop(sHostContext);
            GameNetworkOptimizer.releaseWifiLock();
            MundoDisplayProfile.restore();
        }
    }

    /** Force-stops a virtual app by finishing its tracked guest activities. */
    public static boolean forceStopApp(String packageName, int userId) {
        if (!isValidPackageName(packageName)) {
            return false;
        }
        final String pkg = packageName.trim();
        if (pkg.equals(sActivePackage)) {
            sActivePackage = "";
        }
        final List<Activity> targets = new ArrayList<>();
        synchronized (sGuestActivities) {
            Iterator<GuestActivityRef> it = sGuestActivities.iterator();
            while (it.hasNext()) {
                GuestActivityRef ref = it.next();
                Activity activity = ref.activity.get();
                if (activity == null) {
                    it.remove();
                } else if (pkg.equals(ref.packageName)) {
                    if (!activity.isFinishing()) {
                        targets.add(activity);
                    }
                    it.remove();
                }
            }
        }
        Runnable finish = new Runnable() {
            @Override
            public void run() {
                for (Activity activity : targets) {
                    try {
                        activity.finish();
                    } catch (Throwable ignored) {
                    }
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            finish.run();
        } else {
            new Handler(Looper.getMainLooper()).post(finish);
        }
        MundoKeepAliveService.stop(sHostContext);
        GameNetworkOptimizer.releaseWifiLock();
        MundoDisplayProfile.restore();
        Log.i(TAG, "forceStopApp " + pkg + " finishedActivities=" + targets.size());
        return true;
    }

    /**
     * Compatibility hook for host-side process preloading. A real preload is a
     * host policy decision (for example a dedicated service process); the engine
     * itself only prepares sandbox directories for registered apps here.
     */
    public static void preloadNextProcess() {
        for (VirtualAppRecord record : sApps.values()) {
            ensureSandboxDataDir(record.packageName, record.userId);
        }
    }

    public static void registerCallback(Object callback) {
        if (callback != null && !sCallbacks.contains(callback)) {
            sCallbacks.add(callback);
        }
    }

    public static List<Object> getCallbacks() {
        synchronized (sCallbacks) {
            return new ArrayList<>(sCallbacks);
        }
    }

    /**
     * Registers an interpreter and returns the previously registered handler
     * (or a default forwarder when none was registered) so callers can chain
     * onto the engine's own behaviour, matching the compiled SDK contract.
     */
    public static InvocationHandler addServiceInterpreter(String name, InvocationHandler handler) {
        if (name == null || handler == null) {
            return null;
        }
        InvocationHandler previous = sServiceInterpreters.put(name, handler);
        sInterpreterGeneration++;
        return previous != null ? previous : defaultForwarder(name);
    }

    private static InvocationHandler defaultForwarder(final String name) {
        return (proxy, method, args) -> {
            if (name.startsWith("activity")) {
                return ActivityManagerProxy.invokeDefault(proxy, method, args);
            }
            if (name.startsWith("content") || name.startsWith("settings")
                    || name.startsWith("providers")) {
                return ActivityManagerProxy.invokeProviderDefault(proxy, method, args);
            }
            try {
                return method.invoke(proxy, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable cause = e.getCause();
                throw cause != null ? cause : e;
            }
        };
    }

    public static Map<String, InvocationHandler> getServiceInterpreters() {
        return new HashMap<>(sServiceInterpreters);
    }

    /** Direct lookup without copying the registry (hot-path safe). */
    public static InvocationHandler getServiceInterpreter(String name) {
        return name != null ? sServiceInterpreters.get(name) : null;
    }

    /** Registry generation, bumped on every (re)registration so binder
     *  proxies can cache per-method interpreter resolution safely. */
    public static int getServiceInterpreterGeneration() {
        return sInterpreterGeneration;
    }

    public static Context getHostContext() {
        return sHostContext;
    }

    public static String getActivePackage() {
        return sActivePackage;
    }

    /**
     * True while a virtual session for the package is active in this
     * process (tracked guest activities, or the guest Application exists
     * for the active package). The in-process engine has no OS process for
     * the guest, so this is the session truth that the compiled SDK
     * exposed through running-process queries.
     */
    public static boolean isGuestSessionActive(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return false;
        }
        synchronized (sGuestActivities) {
            for (GuestActivityRef ref : sGuestActivities) {
                Activity activity = ref.activity.get();
                if (activity != null && packageName.equals(ref.packageName)) {
                    return true;
                }
            }
        }
        return packageName.equals(sActivePackage)
                && GuestRuntimeState.guestApplication != null;
    }

    public static void setBoundHostPackage(String packageName) {
        sBoundHostPackage = packageName != null ? packageName.trim() : "";
    }

    public static void setExternalRootDirectory(String path) {
        if (path == null || path.trim().isEmpty()) {
            ensureDefaultExternalRoot();
            return;
        }
        String normalized = path.trim();
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        sExternalRootDirectory = normalized;
    }

    private static synchronized void ensureDefaultExternalRoot() {
        if (sRealExternalStorageDirectory == null) {
            try {
                sRealExternalStorageDirectory = Environment.getExternalStorageDirectory();
            } catch (Throwable t) {
                Log.w(TAG, "getExternalStorageDirectory failed", t);
            }
        }
        if (sExternalRootDirectory == null || sExternalRootDirectory.isEmpty()) {
            File real = sRealExternalStorageDirectory;
            if (real != null) {
                sExternalRootDirectory = new File(real, EXTERNAL_SDCARD_DIR_NAME)
                        .getAbsolutePath();
            }
        }
    }

    /** Real shared-storage root (cached before the native Environment hook runs). */
    public static File getRealExternalStorageDirectory() {
        ensureDefaultExternalRoot();
        return sRealExternalStorageDirectory;
    }

    /** Root containing {@code Android/obb} and {@code Android/data} for guests. */
    public static String getExternalRootDirectory() {
        ensureDefaultExternalRoot();
        return sExternalRootDirectory != null ? sExternalRootDirectory : "";
    }

    private static String key(String pkg, int userId) {
        return userId + ":" + pkg;
    }

    private static void persistRecord(String packageName, int userId) {
        Context context = sHostContext;
        if (context == null) {
            return;
        }
        SharedPreferences sp = context.getSharedPreferences(PREFS, 0);
        String installed = sp.getString(KEY_INSTALLED, "");
        String entry = userId + ":" + packageName;
        if (containsEntry(installed, entry)) {
            return;
        }
        String updated = installed.isEmpty() ? entry : installed + "," + entry;
        sp.edit().putString(KEY_INSTALLED, updated).apply();
    }

    private static void removePersistedRecord(String packageName, int userId) {
        Context context = sHostContext;
        if (context == null) {
            return;
        }
        SharedPreferences sp = context.getSharedPreferences(PREFS, 0);
        String installed = sp.getString(KEY_INSTALLED, "");
        if (installed.isEmpty()) {
            return;
        }
        String entry = userId + ":" + packageName;
        StringBuilder kept = new StringBuilder();
        for (String item : installed.split(",")) {
            if (item.isEmpty() || entry.equals(item)) {
                continue;
            }
            if (kept.length() > 0) {
                kept.append(',');
            }
            kept.append(item);
        }
        SharedPreferences.Editor editor = sp.edit();
        if (kept.length() == 0) {
            editor.remove(KEY_INSTALLED);
        } else {
            editor.putString(KEY_INSTALLED, kept.toString());
        }
        editor.apply();
    }

    private static boolean containsEntry(String installed, String entry) {
        if (installed == null || installed.isEmpty()) {
            return false;
        }
        for (String item : installed.split(",")) {
            if (entry.equals(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidPackageName(String packageName) {
        if (packageName == null) {
            return false;
        }
        String pkg = packageName.trim();
        if (pkg.isEmpty()) {
            return false;
        }
        boolean hasDot = false;
        boolean segmentStart = true;
        for (int i = 0; i < pkg.length(); i++) {
            char c = pkg.charAt(i);
            if (c == '.') {
                if (segmentStart) {
                    return false;
                }
                hasDot = true;
                segmentStart = true;
            } else if (segmentStart) {
                if (!(c == '_' || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))) {
                    return false;
                }
                segmentStart = false;
            } else if (!(c == '_' || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9'))) {
                return false;
            }
        }
        return hasDot && !segmentStart;
    }

    private static String safePathSegment(String packageName) {
        if (isValidPackageName(packageName)) {
            return packageName.trim();
        }
        String value = packageName == null ? "_" : packageName;
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                out.append(c);
            } else {
                out.append('_');
            }
        }
        return out.length() == 0 ? "_" : out.toString();
    }

    /** @return number of entries that could not be deleted. */
    private static int deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return 0;
        }
        int failures = 0;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    failures += deleteRecursively(child);
                }
            }
        }
        if (file.exists() && !file.delete()) {
            failures++;
            File parent = file.getParentFile();
            Log.w(TAG, "delete failed: " + file.getAbsolutePath()
                    + " canWrite=" + file.canWrite()
                    + " parentCanWrite=" + (parent != null && parent.canWrite())
                    + " isAllFilesAccess="
                    + (android.os.Build.VERSION.SDK_INT < 30
                            || android.os.Environment.isExternalStorageManager()));
        }
        return failures;
    }

    // ------------------------------------------------------------------
    // Automatic OBB setup: make sure <externalRoot>/Android/obb/<pkg> has
    // the game's .obb files before launch. Sources searched (readable
    // shared-storage locations): the real /storage/emulated/0/Android/obb,
    // the SdCard mirror itself, and Download folders. Copy runs on a
    // background thread with the VFS redirect bypassed for this thread.
    // ------------------------------------------------------------------

    private static final java.util.Set<String> sObbPreparing =
            java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    public static boolean isGuestObbReady(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return false;
        }
        File dir = obtainAppObbDir(packageName.trim());
        File[] files = dir.listFiles();
        if (files == null) {
            return false;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".obb") && f.length() > 0) {
                return true;
            }
        }
        return false;
    }

    public static void prepareGuestObbAsync(final String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return;
        }
        final String pkg = packageName.trim();
        if (isGuestObbReady(pkg)) {
            Log.i(TAG, "OBB ready in dest pkg=" + pkg + " dir=" + obtainAppObbDir(pkg));
            return;
        }
        if (!sObbPreparing.add(pkg)) {
            Log.i(TAG, "OBB auto-set already running pkg=" + pkg);
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(true);
                    File destDir = obtainAppObbDir(pkg);
                    destDir.mkdirs();
                    File src = findObbSource(pkg);
                    if (src == null) {
                        Log.w(TAG, "OBB auto-set: no .obb source found for " + pkg
                                + " dest=" + destDir
                                + " (put the .obb in Download or Android/obb of the game)");
                        return;
                    }
                    File dest = new File(destDir, src.getName());
                    long srcLen = src.length();
                    if (dest.exists() && dest.length() == srcLen) {
                        Log.i(TAG, "OBB auto-set: dest already identical " + dest);
                        return;
                    }
                    Log.i(TAG, "OBB auto-set: copying " + src.getAbsolutePath()
                            + " -> " + dest.getAbsolutePath() + " bytes=" + srcLen);
                    File tmp = new File(destDir, src.getName() + ".part");
                    if (tmp.exists()) {
                        tmp.delete();
                    }
                    long copied = 0;
                    InputStream in = new FileInputStream(src);
                    try {
                        OutputStream out = new FileOutputStream(tmp);
                        try {
                            byte[] buf = new byte[1 << 20];
                            int n;
                            while ((n = in.read(buf)) > 0) {
                                out.write(buf, 0, n);
                                copied += n;
                            }
                        } finally {
                            out.close();
                        }
                    } finally {
                        in.close();
                    }
                    if (copied != srcLen || tmp.length() != srcLen) {
                        tmp.delete();
                        Log.w(TAG, "OBB auto-set: incomplete copy copied=" + copied
                                + " expected=" + srcLen);
                        return;
                    }
                    if (dest.exists()) {
                        dest.delete();
                    }
                    if (!tmp.renameTo(dest)) {
                        tmp.delete();
                        Log.w(TAG, "OBB auto-set: rename to dest failed " + dest);
                        return;
                    }
                    Log.i(TAG, "OBB auto-set done dest=" + dest.getAbsolutePath()
                            + " bytes=" + dest.length());
                } catch (Throwable t) {
                    Log.w(TAG, "OBB auto-set failed pkg=" + pkg, t);
                } finally {
                    com.featurestic.mundo.engine.nativebridge.NativeCore.setBypassRedirect(false);
                    sObbPreparing.remove(pkg);
                }
            }
        }, "mundo-obb-prepare").start();
    }

    private static File findObbSource(String pkg) {
        File real = getRealExternalStorageDirectory();
        if (real == null) {
            return null;
        }
        File[] dirs = {
                new File(real, "Android/obb/" + pkg),
                new File(real, "SdCard/Android/obb/" + pkg),
                new File(real, "Download"),
                new File(real, "SdCard/Download"),
        };
        String suffix = "." + pkg + ".obb";
        for (File dir : dirs) {
            File[] files = dir.listFiles();
            if (files == null) {
                continue;
            }
            for (File f : files) {
                String name = f.getName();
                if (f.isFile() && f.length() > 0 && name.endsWith(suffix)
                        && (name.startsWith("main.") || name.startsWith("patch."))) {
                    return f;
                }
            }
        }
        return null;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
