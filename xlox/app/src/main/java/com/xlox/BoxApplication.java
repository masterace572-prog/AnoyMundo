package com.xlox;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.xlox.utils.LaunchMode;
import com.xlox.utils.LibManager;
import com.xlox.utils.GameTarget;
import com.xlox.utils.GameWebRouting;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import net_62v.external.IMundoProcessCallback;
import net_62v.external.MetaActivationManager;
import net_62v.external.MetaCore;

public class BoxApplication extends Application
        implements IMundoProcessCallback {

    private static final String TAG = "BoxApplication";
    private static final String LOAD_TAG = "Load";
    private boolean virtualGameProcess;

    static {
        try {
            System.loadLibrary("XloX");
        } catch (UnsatisfiedLinkError e) {
            // Do not swallow this: every JNI call below (Version/Link/Check)
            // depends on libXloX.so. A silent failure used to look like a
            // "lib not loading" bug with no useful log.
            Log.e(TAG, "libXloX.so failed to load", e);
        }
    }

    public static native String getSdkKey();

    public static BoxApplication gApp;

    public static boolean ENABLE_IMGUI = false;

    public static BoxApplication get() {
        return gApp;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MetaCore.setProcessLifecycleCallback(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        gApp = this;
        Log.i(TAG, "Loader diagnostics: " + LibManager.diagnostics(this));
        try {
            MetaActivationManager.activateSdk(getSdkKey());
        } catch (Throwable e) {
            // getSdkKey() is native; an UnsatisfiedLinkError is an Error, not an
            // Exception, and would otherwise kill the process at startup.
            Log.e(TAG, "Activation Error", e);
        }
    }

    /**
     * Called by the virtual container when the game process starts. This is
     * where the downloaded loader library must be injected into the game.
     */
    @Override
    public void onCreate(String processName, String processName2) {
        Log.i(LOAD_TAG, "Virtual process started: " + processName + " / " + processName2
                + " — " + LibManager.diagnostics(this));
        final GameTarget game = GameTarget.forProcess(processName, processName2);
        if (game == null) {
            Log.d(LOAD_TAG, "Ignoring non-game process: " + processName);
            return;
        }

        // The existing OAuth/callback router is BGMI-specific. Do not route
        // Air authentication into com.pubg.imobile when both games are open.
        virtualGameProcess = game == GameTarget.BGMI;
        if (virtualGameProcess) installGameWebRouting(false);
        ENABLE_IMGUI = false;
        Context ctx = gApp != null ? gApp : this;
        // Java floating mode: the container loads libJava.so instead of
        // libbgmi.so. The floating overlay itself runs in the loader process
        // (com.xlox.jfloat); this process only dlopen()s the payload.
        boolean javaMode = LaunchMode.isJava(ctx);
        if (javaMode) publishGameProcessName(game, processName, processName2);
        try {
            File loaderDir = LibManager.loaderDir(ctx);
            File lib = javaMode ? LibManager.javaLibFile(ctx) : LibManager.libFile(ctx, game);
            if (!javaMode && game == GameTarget.BGMI && !LibManager.isElf(lib)) {
                // Legacy BGMI recovery only. Air must be installed canonically
                // by the bundle installer; never revive a withdrawn nested Air file.
                // Handles releases wrapped in a folder or uploaded as lib.so.
                File nested = LibManager.findLib(loaderDir, game);
                if (nested != null && !nested.getAbsolutePath().equals(lib.getAbsolutePath())) {
                    LibManager.installLib(ctx, nested, game);
                    lib = LibManager.libFile(ctx, game);
                }
            }

            Log.i(LOAD_TAG, "Loader diagnostics: " + LibManager.diagnostics(ctx, game));

            if (!LibManager.isElf(lib)) {
                String message = lib.getName() + " NOT FOUND or invalid at " + lib.getAbsolutePath()
                        + " — open the app once so it can download the panel release";
                Log.e(LOAD_TAG, message);
                LibManager.recordLoadError(ctx, game, message);
                return;
            }

            // Android 15+ 16 KB-page devices reject 4 KB-aligned ELF files.
            // Report it explicitly rather than letting the menu silently vanish.
            String alignment = LibManager.alignmentProblem(lib);
            if (alignment != null) {
                Log.e(LOAD_TAG, "ELF alignment: " + alignment);
            }

            // Android 17 (API 37) refuses System.load() on a writable file.
            // The old code deliberately made the library writable here.
            if (!LibManager.makeReadOnly(lib)) {
                Log.w(LOAD_TAG, "Could not mark " + lib.getName() + " read-only; "
                        + "Android 17 may reject System.load()");
            }

            System.load(lib.getAbsolutePath());
            Log.i(LOAD_TAG, lib.getName() + " LOADED from " + lib.getAbsolutePath());
            LibManager.recordLoadSuccess(ctx, game, lib.getAbsolutePath());
        } catch (UnsatisfiedLinkError e) {
            String message = describeLoadFailure(ctx, game, e);
            Log.e(LOAD_TAG, message, e);
            LibManager.recordLoadError(ctx, game, message);
        } catch (Throwable e) {
            String message = (javaMode ? LibManager.JAVA_LIB_NAME : game.libraryName) + " load error: " + e;
            Log.e(LOAD_TAG, message, e);
            LibManager.recordLoadError(ctx, game, message);
        }
    }

    @Override
    public void onInitialized() {
        if (virtualGameProcess) installGameWebRouting(true);
    }

    /**
     * Java floating mode only: sock64 finds the game by scanning pidof /
     * /proc/&lt;pid&gt;/cmdline for the game package name, but the container
     * hosts the game in a stub process whose OS-level name can stay the
     * stub's ("com.xlox:stubN"). The daemon's one-shot scan then misses the
     * game, prints "Game is not running" and exits with code 0. Renaming
     * our own process (argv[0], i.e. /proc/self/cmdline) to the game package
     * lets the scan hit. The container tracks virtual processes by pid, not
     * cmdline, and the name set here is the genuine package name a real
     * install would show.
     */
    private void publishGameProcessName(GameTarget game, String processName, String processName2) {
        final String wanted = game.packageName;
        if (!wanted.equals(processName) && !wanted.equals(processName2)) {
            // A component process (com.pubg.imobile:push etc.): only the main
            // game process gets the package name, so the daemon never attaches
            // to a helper that has no game data mapped.
            Log.i(LOAD_TAG, "Java mode: leaving helper process named " + processName);
            return;
        }
        String before = readSelfCmdline();
        Log.i(LOAD_TAG, "Java mode: game process cmdline=\"" + before + "\" - publishing " + wanted);
        applyProcessName(wanted);
        Thread reassert = new Thread(() -> {
            // The container may rewrite cmdline later during start-up: keep
            // the name in place so a daemon (re)start always finds the game.
            // Daemon thread: it dies with the game process.
            while (true) {
                try {
                    Thread.sleep(2000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                if (!wanted.equals(readSelfCmdline())) applyProcessName(wanted);
            }
        }, "jfloat-procname");
        reassert.setDaemon(true);
        reassert.start();
    }

    private static void applyProcessName(String name) {
        // Process.setArgV0 is hidden from the SDK (compileSdk rejects the
        // symbol), but the framework method still exists - ActivityThread
        // itself uses it to name every app process. Reflection reaches it
        // (greylist: allowed on every targetSdk, at most a logcat warning).
        try {
            java.lang.reflect.Method setArgV0 =
                    android.os.Process.class.getDeclaredMethod("setArgV0", String.class);
            setArgV0.setAccessible(true);
            setArgV0.invoke(null, name);
        } catch (Throwable t) {
            Log.w(LOAD_TAG, "Could not rename the process to " + name, t);
        }
    }

    /** The OS-level process name exactly as pidof and /proc scans see it. */
    private static String readSelfCmdline() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/cmdline"))) {
            String line = reader.readLine();
            if (line == null) return "";
            int nul = line.indexOf('\0');
            return nul >= 0 ? line.substring(0, nul) : line.trim();
        } catch (Throwable t) {
            return "?";
        }
    }

    private void installGameWebRouting(boolean finalPass) {
        try {
            if (finalPass) GameWebRouting.refreshAfterInitialization();
            else GameWebRouting.install();
        } catch (Throwable ignored) {
            // Keep activation/native loading independent; never log Intent data.
            Log.w(TAG, "In-container game web routing is not available yet");
        }
    }

    /** Turn the raw linker error into an actionable, user-facing reason. */
    private String describeLoadFailure(Context ctx, GameTarget game, UnsatisfiedLinkError error) {
        String raw = error == null ? "" : String.valueOf(error.getMessage());
        File lib = LaunchMode.isJava(ctx) ? LibManager.javaLibFile(ctx) : LibManager.libFile(ctx, game);
        String alignment = LibManager.alignmentProblem(lib);
        if (alignment != null) return alignment + " (linker: " + raw + ")";
        if (raw.contains("writable")) {
            return "Android 17 refused a writable native library. Update to the "
                    + "latest loader build (it marks " + lib.getName() + " read-only). Linker: " + raw;
        }
        return lib.getName() + " could not be dlopen'd: " + raw;
    }
}
