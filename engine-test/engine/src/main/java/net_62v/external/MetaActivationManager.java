package net_62v.external;

/**
 * Test-copy stub. The extracted open-source engine has no SDK activation
 * step (the compiled Mundo AAR checks a key via MetaActivationManager).
 * The loader's own licensing lives in its JNI layer and is untouched;
 * this stub only lets the copied app compile and run on the test engine.
 */
public final class MetaActivationManager {

    private MetaActivationManager() {
    }

    public static void activateSdk(String sdkKey) {
        // No activation in the extracted engine.
    }

    public static boolean getActivationStatus() {
        return true;
    }
}
