package com.xlox.glass;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;

/**
 * Capability tiers for Liquid Glass. The tier matrix is fixed by the 2.7.0
 * glass brief:
 *
 *   TIER_LENS  API 33+  blur + vibrancy + AGSL refraction lens + specular rim
 *   TIER_BLUR  API 31-32  blur + vibrancy + tint + rim (no refraction)
 *   TIER_SOLID below 31 or low-end  solid translucent surface + border only
 *
 * Low-end means ActivityManager.isLowRamDevice() OR battery saver on
 * (PowerManager.isPowerSaveMode()); either forces TIER_SOLID. There is no
 * software blur fallback below 31 by design.
 */
public final class GlassCapability {

    public static final int TIER_SOLID = 0;
    public static final int TIER_BLUR = 1;
    public static final int TIER_LENS = 2;

    /** Lab-only override for screenshots of each tier on one device. -1 = auto. */
    private static int debugOverride = -1;

    private GlassCapability() {
    }

    public static int tier(Context context) {
        if (debugOverride != -1) return debugOverride;
        return autoTier(context);
    }

    public static int autoTier(Context context) {
        if (Build.VERSION.SDK_INT < 31 || isLowEnd(context)) return TIER_SOLID;
        return Build.VERSION.SDK_INT >= 33 ? TIER_LENS : TIER_BLUR;
    }

    public static boolean isLowEnd(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null && am.isLowRamDevice()) return true;
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return pm != null && pm.isPowerSaveMode();
    }

    /** Glass sampling runs on TIER_BLUR and above. */
    public static boolean samplesBackdrop(int tier) {
        return tier >= TIER_BLUR;
    }

    public static void setDebugOverride(int tier) {
        debugOverride = tier;
    }

    public static int debugOverride() {
        return debugOverride;
    }

    public static String tierName(int tier) {
        switch (tier) {
            case TIER_LENS: return "LENS";
            case TIER_BLUR: return "BLUR";
            default: return "SOLID";
        }
    }

    /** Next tier when the lab badge is tapped: AUTO -> LENS -> BLUR -> SOLID. */
    public static int nextDebugTier() {
        if (debugOverride == -1) return TIER_LENS;
        if (debugOverride == TIER_LENS) return TIER_BLUR;
        if (debugOverride == TIER_BLUR) return TIER_SOLID;
        return -1;
    }
}
