package com.xlox.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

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
 * All clone/install work runs on a single background thread (the
 * engine installer is not safe to call from the main thread) and
 * results are posted back on the main handler. Nothing here logs
 * URLs or exception text that could carry login data.
 */
public final class GuestApps {
    private static final String TAG = "GuestApps";
    public static final String FACEBOOK = "com.facebook.katana";
    public static final String FACEBOOK_LITE = "com.facebook.lite";
    public static final String VIA = "mark.via.gp";
    private static final String VIA_ASSET = "via.apk";

    public enum Failure { NOT_ON_DEVICE, INSTALL_FAILED }

    public interface Callback {
        void onReady();
        void onFailed(Failure failure);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "guest-app-prep");
        thread.setDaemon(true);
        return thread;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private GuestApps() { }

    /** True when the package is cloned into the virtual space and readable there. */
    public static boolean isCloned(Context context, String packageName) {
        try {
            if (!MetaPackageManager.isInnerAppInstalled(packageName)) return false;
            ApplicationInfo guest = MetaPackageManager.getApplicationInfo(packageName);
            if (guest == null || guest.sourceDir == null) return false;
            File base = new File(guest.sourceDir);
            if (!base.exists() || !base.canRead()) return false;
            // A split install on the host must be mirrored in the clone,
            // otherwise the cloned app is incomplete and crashes on start.
            if (guest.splitSourceDirs == null || guest.splitSourceDirs.length == 0) {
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
     * Clones a host-installed app into the virtual space, splits and
     * all. Blocking: call from a background thread only.
     */
    public static boolean installFromHost(Context context, String packageName) {
        try {
            if (isCloned(context, packageName)) return true;
            ApplicationInfo info = hostInfo(context, packageName);
            if (info == null) return false;
            if (info.splitSourceDirs != null && info.splitSourceDirs.length > 0
                    && info.sourceDir != null) {
                File parent = new File(info.sourceDir).getParentFile();
                if (parent != null && parent.isDirectory() && parent.listFiles() != null) {
                    try {
                        MetaApplicationInstaller.installAppsByPath(parent.getAbsolutePath());
                    } catch (Throwable ignored) { }
                }
                if (!isCloned(context, packageName)) {
                    File stage = stageSplits(context, packageName, info);
                    if (stage != null) {
                        try {
                            MetaApplicationInstaller.installAppsByPath(stage.getAbsolutePath());
                        } catch (Throwable ignored) { }
                    }
                }
            }
            if (!isCloned(context, packageName) && info.sourceDir != null) {
                try {
                    MetaApplicationInstaller.installAppByPath(info.sourceDir);
                } catch (Throwable ignored) { }
            }
            if (!isCloned(context, packageName)) {
                try {
                    MetaApplicationInstaller.cloneApp(packageName);
                } catch (Throwable ignored) { }
            }
            return isCloned(context, packageName);
        } catch (Throwable ignored) {
            Log.w(TAG, "Host clone failed");
            return false;
        }
    }

    /** Stages split APKs (symlinks where possible) for the engine installer. */
    private static File stageSplits(Context context, String packageName, ApplicationInfo info) {
        try {
            File stageDir = new File(context.getFilesDir(), "split_stage/" + packageName);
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
            for (String path : paths) {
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
                        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                        out.flush();
                    }
                    target.setReadable(true, false);
                }
            }
            return stageDir;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Makes the bundled Via login helper available in the virtual
     * space: clones a host-installed Via when present, otherwise
     * installs the APK bundled with the loader. Blocking: call from
     * a background thread only.
     */
    public static boolean installBundledVia(Context context) {
        try {
            if (isCloned(context, VIA)) return true;
            if (isHostInstalled(context, VIA)) return installFromHost(context, VIA);
            File apk = extractViaAsset(context);
            if (apk == null) return false;
            try {
                MetaApplicationInstaller.installAppByPath(apk.getAbsolutePath());
            } catch (Throwable ignored) { }
            return isCloned(context, VIA);
        } catch (Throwable ignored) {
            Log.w(TAG, "Via prepare failed");
            return false;
        }
    }

    private static File extractViaAsset(Context context) throws IOException {
        File dir = new File(context.getFilesDir(), "login-helper");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "via.apk");
        if (out.isFile() && out.length() > 0) return out;
        try (InputStream in = context.getAssets().open(VIA_ASSET);
             OutputStream os = new FileOutputStream(out)) {
            byte[] buffer = new byte[131072];
            int read;
            while ((read = in.read(buffer)) != -1) os.write(buffer, 0, read);
            os.flush();
        }
        out.setReadable(true, false);
        return out;
    }

    /**
     * Setup-time pre-clone: after the loader's permissions are granted
     * (and the app restarts for them), Facebook and the Via helper are
     * cloned into the virtual space once, so the first in-game login
     * attempt already works — no clone-then-retry inside the game.
     * Silent and idempotent: successes are remembered, failures simply
     * retry on the next setup pass. Safe to call on every home start.
     */
    public static void prepareLoginHelpers(Context context) {
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences("guest_login_helpers", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("facebook_ready", false)) {
            ensureFacebook(app, new Callback() {
                @Override
                public void onReady() {
                    prefs.edit().putBoolean("facebook_ready", true).apply();
                }

                @Override
                public void onFailed(Failure failure) {
                    // Retried on the next setup pass; never shown to the user here.
                }
            });
        }
        if (!prefs.getBoolean("via_ready", false)) {
            ensureVia(app, new Callback() {
                @Override
                public void onReady() {
                    prefs.edit().putBoolean("via_ready", true).apply();
                }

                @Override
                public void onFailed(Failure failure) {
                    // Retried on the next setup pass; never shown to the user here.
                }
            });
        }
    }

    /** Ensures a cloned Facebook app is ready; result arrives on the main thread. */
    public static void ensureFacebook(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            boolean ready = false;
            Failure failure = Failure.INSTALL_FAILED;
            try {
                if (clonedFacebook(app) != null) {
                    ready = true;
                } else if (isHostInstalled(app, FACEBOOK)) {
                    ready = installFromHost(app, FACEBOOK);
                } else if (isHostInstalled(app, FACEBOOK_LITE)) {
                    ready = installFromHost(app, FACEBOOK_LITE);
                } else {
                    failure = Failure.NOT_ON_DEVICE;
                }
            } catch (Throwable ignored) { }
            post(callback, ready, failure);
        });
    }

    /** Ensures the Via web login helper is cloned; result arrives on the main thread. */
    public static void ensureVia(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            boolean ready = false;
            try {
                ready = installBundledVia(app);
            } catch (Throwable ignored) { }
            post(callback, ready, Failure.INSTALL_FAILED);
        });
    }

    private static void post(Callback callback, boolean ready, Failure failure) {
        if (callback == null) return;
        MAIN.post(() -> {
            if (ready) callback.onReady();
            else callback.onFailed(failure);
        });
    }

    /** Launches a cloned guest app inside the virtual space. */
    public static boolean launchGuestApp(Context context, String packageName) {
        try {
            MetaActivityManager.launchAppWithSplash(context, packageName);
            return true;
        } catch (Throwable ignored) {
            try {
                MetaActivityManager.launchApp(packageName);
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "Guest launch failed");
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
            } catch (Throwable ignored) { }
            if (info != null && VIA.equals(info.packageName) && info.enabled && info.name != null) {
                view.setComponent(new ComponentName(info.packageName, info.name));
            }
            MetaActivityManager.launchIntent(view, GameLoginRouter.USER);
            return true;
        } catch (Throwable ignored) {
            Log.w(TAG, "Via link open failed");
            return false;
        }
    }
}
