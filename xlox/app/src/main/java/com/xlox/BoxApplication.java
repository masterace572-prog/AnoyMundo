package com.xlox;

import android.app.Application;
import android.content.Context;

import android.util.Log;

import com.xlox.utils.CrashLog;
import com.xlox.utils.CrashSignal;
import com.xlox.utils.LibManager;
import com.xlox.utils.GameTarget;
import com.xlox.utils.GameDeviceIdentity;
import com.xlox.utils.GameWebRouting;

import java.io.File;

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
        } catch (Throwable e) {
            // Do not swallow this: every JNI call below (Version/Link/Check)
            // depends on libXloX.so. A silent failure used to look like a
            // "lib not loading" bug with no useful log. Throwable (not just
            // UnsatisfiedLinkError) so a class-initialization failure on a
            // new Android release cannot kill the process before any UI.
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
        // The Android system font scale is the only text size this app applies:
        // no preference of ours rewrites the configuration here (reading
        // SharedPreferences this early would also NPE, the Application object is
        // not attached yet).
        super.attachBaseContext(base);
        try {
            MetaCore.setProcessLifecycleCallback(this);
        } catch (Throwable t) {
            // A container callback failure must not kill the process at
            // startup on a device/Android version the SDK dislikes.
            Log.e(TAG, "Process lifecycle callback unavailable", t);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        gApp = this;
        // Crash diagnostics from the earliest safe point, in every
        // process (host and virtual game): records the marker and a
        // shareable sanitized stack trace, then chains to the platform
        // handler unchanged.
        CrashSignal.install(this);
        Log.i(TAG, "Loader diagnostics: " + LibManager.diagnostics(this));
        try {
            MetaActivationManager.activateSdk(getSdkKey());
        } catch (Throwable e) {
            // getSdkKey() is native; an UnsatisfiedLinkError is an Error, not an
            // Exception, and would otherwise kill the process at startup.
            Log.e(TAG, "Activation Error", e);
        }
        // Also install from host startup: the virtual-process callback below
        // is not the only path that can precede a game sign-in, and the
        // routing chain must already exist when the game SDK fires its
        // first provider auth intent. Registration is idempotent; the
        // post-initialization refresh re-chains the final handler table.
        installGameWebRouting(false);
    }

    /**
     * Called by the virtual container when the game process starts. This is
     * where the downloaded loader library must be injected into the game.
     * Nothing in here may escape: a throwable reaching the container's
     * game-process callback can be treated as a fatal game boot failure,
     * so the whole start runs inside a guard and records a crash log.
     */
    @Override
    public void onCreate(String processName, String processName2) {
        try {
            onVirtualProcessStartedInternal(processName, processName2);
        } catch (Throwable t) {
            Log.e(LOAD_TAG, "Virtual process start failed; continuing without loader setup", t);
            CrashLog.write(this, Thread.currentThread(), t);
        }
    }

    private void onVirtualProcessStartedInternal(String processName, String processName2) {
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
        if (virtualGameProcess) installGameDeviceIdentityEarly();
        ENABLE_IMGUI = false;
        Context ctx = gApp != null ? gApp : this;
        try {
            File loaderDir = LibManager.loaderDir(ctx);
            File lib = LibManager.libFile(ctx, game);
            if (game == GameTarget.BGMI && !LibManager.isElf(lib)) {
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
                String message = game.libraryName + " NOT FOUND or invalid at " + lib.getAbsolutePath()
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

            // User bisect/workaround (Settings > Loader library): with
            // the library off the game launches on its own, which tells
            // a crash apart from this library on new Android releases.
            if (!LibManager.isLibEnabled(ctx)) {
                Log.i(LOAD_TAG, "Loader library disabled in Settings; launching the game without it");
                return;
            }

            // Android 17 (API 37) refuses System.load() on a writable file.
            // The old code deliberately made the library writable here.
            if (!LibManager.makeReadOnly(lib)) {
                Log.w(LOAD_TAG, "Could not mark " + lib.getName() + " read-only; "
                        + "Android 17 may reject System.load()");
            }

            System.load(lib.getAbsolutePath());
            Log.i(LOAD_TAG, game.libraryName + " LOADED from " + lib.getAbsolutePath());
            LibManager.recordLoadSuccess(ctx, game, lib.getAbsolutePath());
        } catch (UnsatisfiedLinkError e) {
            String message = describeLoadFailure(ctx, game, e);
            Log.e(LOAD_TAG, message, e);
            LibManager.recordLoadError(ctx, game, message);
        } catch (Throwable e) {
            String message = game.libraryName + " load error: " + e;
            Log.e(LOAD_TAG, message, e);
            LibManager.recordLoadError(ctx, game, message);
        }
    }

    @Override
    public void onInitialized() {
        if (virtualGameProcess) installGameWebRouting(true);
        if (virtualGameProcess) installGameDeviceIdentityFinal();
    }

    private void installGameDeviceIdentityEarly() {
        try {
            GameDeviceIdentity.installEarly(this);
        } catch (Throwable ignored) {
            // Keep activation/native loading independent; the game simply
            // keeps its original Android ID when no hook is available.
            Log.w(TAG, "In-container device identity (early) was unavailable");
        }
    }

    private void installGameDeviceIdentityFinal() {
        try {
            GameDeviceIdentity.installFinal(this);
        } catch (Throwable ignored) {
            Log.w(TAG, "In-container device identity was unavailable");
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
        File lib = LibManager.libFile(ctx, game);
        String alignment = LibManager.alignmentProblem(lib);
        if (alignment != null) return alignment + " (linker: " + raw + ")";
        if (raw.contains("writable")) {
            return "Android 17 refused a writable native library. Update to the "
                    + "latest loader build (it marks " + game.libraryName + " read-only). Linker: " + raw;
        }
        return game.libraryName + " could not be dlopen'd: " + raw;
    }
}
