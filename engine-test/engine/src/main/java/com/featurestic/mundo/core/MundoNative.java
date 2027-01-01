// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * JNI bridge for the virtual engine.
 *
 * <p>The native library {@code libmoot.so} is built from
 * {@code src/main/cpp} and provides the framework hooks, path redirection and
 * hidden-API exemption. If the library cannot be loaded, {@link #isLoaded()}
 * returns {@code false} and every native hook is skipped so the Java-only
 * fallback still runs. Native hooks also refuse to install on/after
 * 2027-01-01 00:00:00 device-local time (checked in C++ via local timezone).</p>
 */
public final class MundoNative {

    private static volatile boolean sLoaded;

    static {
        try {
            System.loadLibrary("c++_shared");
        } catch (Throwable ignored) {
        }
        try {
            System.loadLibrary("moot");
            sLoaded = true;
        } catch (Throwable t) {
            // 16 KB-page devices (Android 15+ on select hardware) reject
            // this 4 KB-aligned build; the Java fallback then carries the
            // engine without native VFS hooks.
            android.util.Log.w("MundoNative",
                    "libmoot failed to load; Java fallback active", t);
            sLoaded = false;
        }
    }

    private MundoNative() {
    }

    private static volatile boolean sVfsHooksInstalled;

    public static boolean isLoaded() {
        return sLoaded;
    }

    /**
     * Records the result of a {@code nativeInstallVfsHooks()} call. The
     * native layer reports {@code false} when hooks are refused (e.g. the
     * binary's built-in date cutoff) while the library itself loaded fine;
     * the Java fallback then carries the engine. Surfaced in diagnostics.
     */
    public static void noteVfsHooksInstalled(boolean installed) {
        if (installed) {
            sVfsHooksInstalled = true;
        }
    }

    public static boolean isVfsHooksInstalled() {
        return sVfsHooksInstalled;
    }

    /** hostPkg, targetPkg, sandbox data dir, OBB dir. */
    public static native void nativeInit(String hostPkg, String targetPkg,
                                         String dataDir, String obbDir);

    /** Installs filesystem redirection hooks for the virtual app's sandbox. */
    public static native boolean nativeInstallVfsHooks();

    /** Optional native hidden-API exemption (returns true when applied). */
    public static native boolean nativeExemptHiddenApi();

    /** Optional human-readable native engine version. */
    public static native String nativeGetEngineVersion();

    public static native boolean nativeIsStreamproofEnabled();

    public static native void nativeSetStreamproof(boolean enabled);
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
