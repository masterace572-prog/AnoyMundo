package com.pubgm;

import android.app.Application;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;
import com.pubgm.utils.FLog;
import com.google.android.material.color.DynamicColors;
import java.io.File;
import net_62v.external.IMundoProcessCallback;
import net_62v.external.MetaActivationManager;
import net_62v.external.MetaCore;
import org.lsposed.lsparanoid.Obfuscate;

@Obfuscate
public class BoxApplication extends Application implements IMundoProcessCallback {

    private static final String TAG = "BoxApplication";

    // Mundo container SDK key (same build as the loader's container).
    private static final String SDK_KEY = "OH8BRKOYC6VZXFGZGHUB";

    public static BoxApplication gApp;
    private native String BoxApp();

    // Container memory-read bridge for sock64 (see Main.cpp).
    public static native void nativeSetDumpable(boolean enable);
    public static native void nativeSetGamePid(int pid);
    public static native int nativeGetGamePid();

    public static BoxApplication get() {
        return gApp;
    }

    private final String[] process_names = {
            "com.pubg.krmobile",   // KOREA - 1
            "com.tencent.ig",      // GLOBAL - 2
            "com.rekoo.pubgm",     // TAIWAN - 3
            "com.vng.pubgmobile",  // VIETNAM - 4
            "com.pubg.imobile"     // BGMI - 5
    };

    static {
        try {
            System.loadLibrary("client");
        } catch (Throwable w) {
            Log.e(TAG, "libclient load failed", w);
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        // Mundo container: register the lifecycle callback. The container's own
        // provider (auto-init) performs the base attach.
        try {
            MetaCore.setProcessLifecycleCallback(this);
        } catch (Throwable e) {
            Log.e(TAG, "setProcessLifecycleCallback failed", e);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        gApp = this;

        // Global Crash Handler for Stability - never let the process die silently.
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
                Log.e(TAG, "Uncaught exception in thread " + thread.getName(), throwable));

        // Container activation. Any failure here must never kill the app.
        try {
            MetaActivationManager.activateSdk(SDK_KEY);
        } catch (Throwable e) {
            Log.e(TAG, "Activation Error", e);
        }

        try {
            DynamicColors.applyToActivitiesIfAvailable(this);
        } catch (Throwable ignored) {}
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
    }

    /**
     * Mundo container callback: runs inside each virtual process as it starts.
     * This is where the game process is identified, marked dumpable (so sock64
     * can read its memory under the same uid), and its real PID published for
     * the host process (native globals do not cross process boundaries, so the
     * PID goes through a status file in the shared files dir).
     */
    @Override
    public void onCreate(String packageName, String processName) {
        Log.i(TAG, "Virtual process started: " + packageName + " / " + processName);
        try {
            for (String pkg : process_names) {
                if (pkg.equals(packageName) || pkg.equals(processName)) {
                    publishGameProcess(pkg);
                    // BGMI loader
                    if ("com.pubg.imobile".equals(pkg)) {
                        try {
                            File p1 = new File(getFilesDir(), "loader/libbgmi.so");
                            if (p1.exists()) {
                                System.load(p1.getAbsolutePath());
                                Log.d(TAG, "Loaded libbgmi.so for BGMI");
                            } else {
                                Log.e(TAG, "libbgmi.so not found!");
                            }
                        } catch (Throwable t) {
                            Log.e(TAG, "libbgmi load failed", t);
                        }
                    }
                    return;
                }
            }
            Log.d(TAG, "Ignoring non-game process: " + processName);
        } catch (Throwable e) {
            Log.e(TAG, "Virtual process callback error", e);
        }
    }

    /** Status file both container processes share (same uid, shared files dir). */
    private static final String PROC_STATUS_FILE = "zero_proc_status.txt";

    private void publishGameProcess(String pkg) {
        final int pid = android.os.Process.myPid();
        int dp = -1;
        try {
            nativeSetDumpable(true);
            dp = 1;
        } catch (Throwable t) {
            Log.w(TAG, "Could not mark the game process dumpable", t);
        }
        applyProcessName(pkg);
        writeProcStatus("pid=" + pid + " game=" + pkg + " dp=" + dp);
        Log.i(TAG, "Game process published: pid=" + pid + " dp=" + dp);

        // The container may rewrite cmdline later during start-up: keep the
        // package name in place so a daemon (re)start always finds the game,
        // and keep the status file fresh.
        final int dpFinal = dp;
        Thread reassert = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000L);
                } catch (InterruptedException e) {
                    return;
                }
                applyProcessName(pkg);
                writeProcStatus("pid=" + pid + " game=" + pkg + " dp=" + dpFinal);
            }
        }, "zero-procname");
        reassert.setDaemon(true);
        reassert.start();
    }

    private void writeProcStatus(String status) {
        try {
            File tmp = new File(getFilesDir(), PROC_STATUS_FILE + ".tmp");
            try (java.io.FileWriter writer = new java.io.FileWriter(tmp, false)) {
                writer.write("v1 " + System.currentTimeMillis() + " " + status);
            }
            tmp.renameTo(new File(getFilesDir(), PROC_STATUS_FILE));
        } catch (Throwable t) {
            Log.w(TAG, "Could not write the game process status", t);
        }
    }

    private static void applyProcessName(String name) {
        // Process.setArgV0 is hidden from the SDK; the framework method still
        // exists - ActivityThread itself uses it to name every app process.
        try {
            java.lang.reflect.Method setArgV0 =
                    android.os.Process.class.getDeclaredMethod("setArgV0", String.class);
            setArgV0.setAccessible(true);
            setArgV0.invoke(null, name);
        } catch (Throwable t) {
            Log.w(TAG, "Could not rename the process to " + name, t);
        }
    }

    /** Read the game PID published by the virtual game process, or -1. */
    public static int readGamePid(Context ctx) {
        try {
            File file = new File(ctx.getFilesDir(), PROC_STATUS_FILE);
            if (!file.isFile() || file.length() <= 0 || file.length() > 512) return -1;
            java.io.FileInputStream in = new java.io.FileInputStream(file);
            byte[] data = new byte[(int) file.length()];
            int read = in.read(data);
            in.close();
            if (read <= 0) return -1;
            String body = new String(data, 0, read).trim();
            String[] head = body.split(" ", 3);
            if (head.length < 3 || !"v1".equals(head[0])) return -1;
            long at = Long.parseLong(head[1]);
            // Ignore reports from a previous launch (older than 3 minutes).
            if (Math.abs(System.currentTimeMillis() - at) > 180000L) return -1;
            for (String part : head[2].split(" ")) {
                if (part.startsWith("pid=")) return Integer.parseInt(part.substring(4));
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not read the game process status", t);
        }
        return -1;
    }

    @Override
    public void onInitialized() {
        // Container finished initializing the virtual process.
    }

    public void toast(CharSequence msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
