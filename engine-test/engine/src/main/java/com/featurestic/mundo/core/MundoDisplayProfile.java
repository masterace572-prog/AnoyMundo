// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Display / device profile applied to guest sessions.
 *
 * <p>Games such as BGMI gate their 120 FPS ("Ultra Extreme") option on two
 * things: a device model on the publisher's whitelist, and a display that
 * reports a 120 Hz mode. Outside the loader both gates can cap the game at
 * 60 FPS even on 120 Hz hardware. For whitelisted game packages this class:
 * </p>
 * <ul>
 *   <li>presents a flagship 120 Hz model through {@code android.os.Build}
 *       (the fields UE4/Tencent read via JNI to pick the device profile),</li>
 *   <li>patches the default {@code Display}'s info so Java-side refresh-rate
 *       queries report up to 120 Hz (a synthetic 120 Hz mode is added only
 *       when the panel has none), and</li>
 *   <li>records the best real mode so every guest window can request it
 *       ({@link Window#setPreferredDisplayModeId} / setPreferredRefreshRate),
 *       which makes the system compositor actually run the panel at that
 *       rate for the game.</li>
 * </ul>
 *
 * <p>For all other guests only the window mode request applies (real modes
 * only, no spoofing). Everything applied here is restored when the guest
 * session ends ({@link MundoEngine#forceStopApp} / last guest activity
 * destroyed), so the host loader keeps its real identity. The panel itself
 * still bounds what is physically shown: a 60 Hz-only panel cannot display
 * 120 FPS, and the engine cannot invent refresh modes the hardware lacks —
 * the synthetic mode only satisfies software capability checks.</p>
 */
public final class MundoDisplayProfile {

    private static final String TAG = "MundoDisplay";

    /** Highest FPS the unlock targets, per product requirement. */
    public static final int MAX_UNLOCK_FPS = 120;

    // Packages whose in-game FPS tier is device-model gated. The model
    // profile below is a Galaxy S24 Ultra (SM-S928B), a model Krafton
    // certifies for the 120 FPS Ultra Extreme option.
    private static final String[] FPS_GATED_PACKAGES = {
            "com.pubg.imobile",   // BGMI
            "com.tencent.ig",     // PUBG Mobile
            "com.rekoo.pubgm"     // PUBG Mobile KR
    };

    private static final String SPOOF_MODEL = "SM-S928B";
    private static final String SPOOF_MANUFACTURER = "samsung";
    private static final String SPOOF_BRAND = "samsung";
    private static final String SPOOF_DEVICE = "e3q";
    private static final String SPOOF_PRODUCT = "e3qx";
    private static final String SPOOF_HARDWARE = "qcom";

    private static final String[] SPOOF_FIELDS = {
            "MODEL", "MANUFACTURER", "BRAND", "DEVICE", "PRODUCT", "HARDWARE"
    };
    private static final String[] SPOOF_VALUES = {
            SPOOF_MODEL, SPOOF_MANUFACTURER, SPOOF_BRAND,
            SPOOF_DEVICE, SPOOF_PRODUCT, SPOOF_HARDWARE
    };

    private static volatile boolean sApplied;
    private static volatile String sAppliedPackage = "";
    private static volatile int sBestModeId = -1;
    private static volatile float sBestRealRate;
    private static volatile float sRealMaxRate;
    private static volatile boolean sDisplayPatched;

    private static final HashMap<String, String> sSavedBuild = new HashMap<>();

    // Saved DisplayInfo state for restore (fields resolved by name so this
    // tolerates framework changes across Android versions).
    private static Object sDisplayInfo;
    private static Field sRefreshRateField;
    private static Field sSupportedModesField;
    private static Field sDefaultModeField;
    private static Object sSavedRefreshRate;
    private static Object sSavedSupportedModes;
    private static Object sSavedDefaultMode;

    private MundoDisplayProfile() {
    }

    public static boolean isFpsGatedPackage(String packageName) {
        if (packageName == null) {
            return false;
        }
        for (String pkg : FPS_GATED_PACKAGES) {
            if (pkg.equals(packageName)) {
                return true;
            }
        }
        return false;
    }

    /** One-line diagnostic summary (crash report / profile file). */
    public static String describe() {
        return "applied=" + sApplied
                + " pkg=" + sAppliedPackage
                + " model=" + Build.MODEL
                + " realMaxRate=" + sRealMaxRate
                + " bestRealRate=" + sBestRealRate
                + " bestModeId=" + sBestModeId
                + " targetFps=" + GameNetworkOptimizer.getTargetFps()
                + " displayPatched=" + sDisplayPatched;
    }

    /**
     * Applies the profile for a guest session. Idempotent per package:
     * re-applying for the same package is a no-op, applying for a different
     * package restores the previous profile first.
     */
    public static void applyForGuest(Context context, String guestPackage) {
        if (context == null || guestPackage == null || guestPackage.isEmpty()) {
            return;
        }
        synchronized (MundoDisplayProfile.class) {
            if (sApplied && guestPackage.equals(sAppliedPackage)) {
                return;
            }
            if (sApplied) {
                restoreLocked();
            }

            final boolean fpsGated = isFpsGatedPackage(guestPackage);
            Display display = null;
            Display.Mode[] realModes = null;
            int nativeWidth = 0;
            int nativeHeight = 0;
            float realMax = 0f;
            float bestRate = 0f;
            int bestModeId = -1;

            try {
                WindowManager wm = (WindowManager) context.getSystemService(
                        Context.WINDOW_SERVICE);
                display = wm != null ? wm.getDefaultDisplay() : null;
            } catch (Throwable ignored) {
            }
            if (display != null) {
                try {
                    realMax = display.getRefreshRate();
                } catch (Throwable ignored) {
                }
                bestRate = realMax;
                if (Build.VERSION.SDK_INT >= 23) {
                    try {
                        realModes = display.getSupportedModes();
                    } catch (Throwable ignored) {
                    }
                    try {
                        Display.Mode current = display.getMode();
                        if (current != null) {
                            nativeWidth = current.getPhysicalWidth();
                            nativeHeight = current.getPhysicalHeight();
                        }
                    } catch (Throwable ignored) {
                    }
                    if (realModes != null) {
                        for (Display.Mode mode : realModes) {
                            if (mode == null) {
                                continue;
                            }
                            float rate = mode.getRefreshRate();
                            if (rate > realMax) {
                                realMax = rate;
                            }
                            boolean nativeSize = nativeWidth == 0
                                    || (mode.getPhysicalWidth() == nativeWidth
                                            && mode.getPhysicalHeight() == nativeHeight);
                            if (nativeSize && rate <= MAX_UNLOCK_FPS + 0.5f
                                    && rate > bestRate) {
                                bestRate = rate;
                                bestModeId = mode.getModeId();
                            }
                        }
                    }
                }
            }

            sRealMaxRate = realMax;
            sBestRealRate = bestRate;
            sBestModeId = bestModeId;

            int unlockTarget = fpsGated ? MAX_UNLOCK_FPS
                    : Math.round(bestRate > 0 ? bestRate : realMax);
            if (unlockTarget > 0) {
                GameNetworkOptimizer.setTargetFps(unlockTarget);
            }

            boolean spoofed = false;
            if (fpsGated) {
                spoofed = applyBuildSpoof();
            }
            boolean patched = false;
            if (fpsGated && display != null) {
                patched = patchDisplayInfo(display, realModes,
                        nativeWidth, nativeHeight);
            }

            sApplied = true;
            sAppliedPackage = guestPackage;
            sDisplayPatched = patched;
            Log.i(TAG, "applied pkg=" + guestPackage
                    + " fpsGated=" + fpsGated
                    + " spoofed=" + spoofed
                    + " realMax=" + realMax
                    + " bestRealRate=" + bestRate
                    + " bestModeId=" + bestModeId
                    + " targetFps=" + GameNetworkOptimizer.getTargetFps()
                    + " displayPatched=" + patched
                    + " modelNow=" + Build.MODEL);
            writeProfileFile(context, guestPackage, fpsGated, spoofed, patched);
        }
    }

    /**
     * Requests the best real display mode for a guest window. Uses real mode
     * IDs only: the system validates them, and real modes are what actually
     * switch the panel. Called for guest activities at create and resume.
     */
    // Window.setPreferredDisplayModeId / setPreferredRefreshRate are
    // SystemApi-hidden in the public SDK stub, so they are invoked
    // reflectively (this process holds hidden-API exemptions during a
    // guest session). Method objects are resolved once.
    private static volatile java.lang.reflect.Method sSetModeIdMethod;
    private static volatile boolean sSetModeIdResolved;
    private static volatile java.lang.reflect.Method sSetRefreshRateMethod;
    private static volatile boolean sSetRefreshRateResolved;

    public static void applyToWindow(Window window) {
        if (window == null) {
            return;
        }
        int modeId = sBestModeId;
        float bestRate = sBestRealRate;
        if (modeId < 0 && bestRate <= 0) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && modeId >= 0) {
            try {
                java.lang.reflect.Method method = setModeIdMethod();
                if (method != null) {
                    method.invoke(window, Integer.valueOf(modeId));
                }
            } catch (Throwable ignored) {
            }
        }
        if (Build.VERSION.SDK_INT >= 30 && bestRate > 0) {
            try {
                java.lang.reflect.Method method = setRefreshRateMethod();
                if (method != null) {
                    method.invoke(window, Float.valueOf(
                            Math.min(bestRate, (float) MAX_UNLOCK_FPS)));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static java.lang.reflect.Method setModeIdMethod() {
        if (sSetModeIdMethod != null || sSetModeIdResolved) {
            return sSetModeIdMethod;
        }
        synchronized (MundoDisplayProfile.class) {
            if (!sSetModeIdResolved) {
                try {
                    java.lang.reflect.Method found = Window.class.getMethod(
                            "setPreferredDisplayModeId", Integer.TYPE);
                    found.setAccessible(true);
                    sSetModeIdMethod = found;
                } catch (Throwable ignored) {
                }
                sSetModeIdResolved = true;
            }
            return sSetModeIdMethod;
        }
    }

    private static java.lang.reflect.Method setRefreshRateMethod() {
        if (sSetRefreshRateMethod != null || sSetRefreshRateResolved) {
            return sSetRefreshRateMethod;
        }
        synchronized (MundoDisplayProfile.class) {
            if (!sSetRefreshRateResolved) {
                try {
                    java.lang.reflect.Method found = Window.class.getMethod(
                            "setPreferredRefreshRate", Float.TYPE);
                    found.setAccessible(true);
                    sSetRefreshRateMethod = found;
                } catch (Throwable ignored) {
                }
                sSetRefreshRateResolved = true;
            }
            return sSetRefreshRateMethod;
        }
    }

    /** Restores Build fields and Display info to their saved values. */
    public static void restore() {
        synchronized (MundoDisplayProfile.class) {
            restoreLocked();
        }
    }

    private static void restoreLocked() {
        if (!sApplied && sSavedBuild.isEmpty() && !sDisplayPatched) {
            return;
        }
        for (HashMap.Entry<String, String> entry : sSavedBuild.entrySet()) {
            setBuildField(entry.getKey(), entry.getValue());
        }
        sSavedBuild.clear();
        try {
            if (sDisplayInfo != null) {
                if (sRefreshRateField != null && sSavedRefreshRate != null) {
                    sRefreshRateField.setAccessible(true);
                    sRefreshRateField.set(sDisplayInfo, sSavedRefreshRate);
                }
                if (sSupportedModesField != null && sSavedSupportedModes != null) {
                    sSupportedModesField.setAccessible(true);
                    sSupportedModesField.set(sDisplayInfo, sSavedSupportedModes);
                }
                if (sDefaultModeField != null && sSavedDefaultMode != null) {
                    sDefaultModeField.setAccessible(true);
                    sDefaultModeField.set(sDisplayInfo, sSavedDefaultMode);
                }
            }
        } catch (Throwable ignored) {
        }
        sDisplayInfo = null;
        sRefreshRateField = null;
        sSupportedModesField = null;
        sDefaultModeField = null;
        sSavedRefreshRate = null;
        sSavedSupportedModes = null;
        sSavedDefaultMode = null;
        sApplied = false;
        sAppliedPackage = "";
        sDisplayPatched = false;
        sBestModeId = -1;
        sBestRealRate = 0f;
        sRealMaxRate = 0f;
        try {
            GameNetworkOptimizer.setTargetFps(60);
        } catch (Throwable ignored) {
        }
        Log.i(TAG, "restored modelNow=" + Build.MODEL);
    }

    // ---------------------------------------------------------------- Build

    private static boolean applyBuildSpoof() {
        boolean anySet = false;
        for (int i = 0; i < SPOOF_FIELDS.length; i++) {
            String name = SPOOF_FIELDS[i];
            String value = SPOOF_VALUES[i];
            try {
                Field field = Build.class.getDeclaredField(name);
                field.setAccessible(true);
                Object current = field.get(null);
                if (!sSavedBuild.containsKey(name) && current instanceof String) {
                    sSavedBuild.put(name, (String) current);
                }
                if (setStaticFinalString(field, value)) {
                    anySet = true;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Build spoof failed for " + name, t);
            }
        }
        return anySet;
    }

    private static void setBuildField(String name, String value) {
        try {
            Field field = Build.class.getDeclaredField(name);
            field.setAccessible(true);
            setStaticFinalString(field, value);
        } catch (Throwable ignored) {
        }
    }

    /** Sets a static final String field reflectively; best-effort layered. */
    private static boolean setStaticFinalString(Field field, String value) {
        try {
            clearFinalModifier(field);
            field.set(null, value);
            return value.equals(field.get(null));
        } catch (Throwable ignored) {
        }
        // Fallback for ROMs where the modifiers hack is filtered out.
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            java.lang.reflect.Method baseMethod = unsafeClass.getMethod(
                    "staticFieldBase", Field.class);
            java.lang.reflect.Method offsetMethod = unsafeClass.getMethod(
                    "staticFieldOffset", Field.class);
            java.lang.reflect.Method putMethod = unsafeClass.getMethod(
                    "putObject", Object.class, Long.TYPE, Object.class);
            Object base = baseMethod.invoke(unsafe, field);
            long offset = (Long) offsetMethod.invoke(unsafe, field);
            putMethod.invoke(unsafe, base, offset, value);
            return value.equals(field.get(null));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void clearFinalModifier(Field field) {
        try {
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(field, field.getModifiers()
                    & ~java.lang.reflect.Modifier.FINAL);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------- Display

    /**
     * Raises the refresh rate reported by the default Display to 120 Hz for
     * Java-side capability checks. Adds a synthetic 120 Hz mode only when the
     * panel exposes none; real mode lists are saved for restore.
     */
    private static boolean patchDisplayInfo(Display display, Display.Mode[] realModes,
                                            int nativeWidth, int nativeHeight) {
        try {
            Field infoField = findField(display.getClass(), "mDisplayInfo");
            if (infoField == null) {
                return false;
            }
            infoField.setAccessible(true);
            Object info = infoField.get(display);
            if (info == null) {
                return false;
            }
            Field refreshField = findField(info.getClass(), "refreshRate");
            Field supportedField = findField(info.getClass(), "supportedModes");
            if (supportedField == null) {
                supportedField = findField(info.getClass(), "modes");
            }
            Field defaultField = findField(info.getClass(), "defaultMode");

            sDisplayInfo = info;
            sRefreshRateField = refreshField;
            sSupportedModesField = supportedField;
            sDefaultModeField = defaultField;
            if (refreshField != null) {
                refreshField.setAccessible(true);
                sSavedRefreshRate = refreshField.get(info);
            }
            if (supportedField != null) {
                supportedField.setAccessible(true);
                sSavedSupportedModes = supportedField.get(info);
            }
            if (defaultField != null) {
                defaultField.setAccessible(true);
                sSavedDefaultMode = defaultField.get(info);
            }

            boolean has120 = false;
            int maxModeId = -1;
            if (realModes != null) {
                for (Display.Mode mode : realModes) {
                    if (mode == null) {
                        continue;
                    }
                    maxModeId = Math.max(maxModeId, mode.getModeId());
                    boolean nativeSize = nativeWidth == 0
                            || (mode.getPhysicalWidth() == nativeWidth
                                    && mode.getPhysicalHeight() == nativeHeight);
                    if (nativeSize && mode.getRefreshRate() >= MAX_UNLOCK_FPS - 1f) {
                        has120 = true;
                    }
                }
            }

            if (!has120 && Build.VERSION.SDK_INT >= 23) {
                Display.Mode fake = createMode(maxModeId + 1,
                        nativeWidth, nativeHeight, (float) MAX_UNLOCK_FPS);
                if (fake == null) {
                    return false;
                }
                if (supportedField != null && realModes != null) {
                    Display.Mode[] extended = Arrays.copyOf(
                            realModes, realModes.length + 1);
                    extended[realModes.length] = fake;
                    supportedField.set(info, extended);
                }
                if (defaultField != null) {
                    defaultField.set(info, fake);
                }
            }

            if (refreshField != null) {
                float current = refreshField.getFloat(info);
                if (current < MAX_UNLOCK_FPS) {
                    refreshField.setFloat(info, (float) MAX_UNLOCK_FPS);
                }
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "DisplayInfo patch failed", t);
            return false;
        }
    }

    private static Display.Mode createMode(int id, int width, int height,
                                           float refreshRate) {
        try {
            Class<?> modeClass = Class.forName("android.view.Display$Mode");
            Constructor<?> ctor = modeClass.getDeclaredConstructor(
                    Integer.TYPE, Integer.TYPE, Integer.TYPE, Float.TYPE);
            ctor.setAccessible(true);
            return (Display.Mode) ctor.newInstance(
                    Integer.valueOf(id), Integer.valueOf(width),
                    Integer.valueOf(height), Float.valueOf(refreshRate));
        } catch (Throwable t) {
            Log.w(TAG, "Display.Mode synthesis failed", t);
            return null;
        }
    }

    // --------------------------------------------------------------- files

    private static void writeProfileFile(Context context, String pkg,
                                         boolean fpsGated, boolean spoofed,
                                         boolean patched) {
        OutputStreamWriter writer = null;
        try {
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
            StringBuilder out = new StringBuilder();
            out.append("package=").append(pkg).append('\n');
            out.append("fpsGated=").append(fpsGated).append('\n');
            out.append("spoofed=").append(spoofed).append('\n');
            out.append("modelNow=").append(Build.MODEL).append('\n');
            out.append("manufacturerNow=").append(Build.MANUFACTURER).append('\n');
            out.append("realMaxRate=").append(sRealMaxRate).append('\n');
            out.append("bestRealRate=").append(sBestRealRate).append('\n');
            out.append("bestModeId=").append(sBestModeId).append('\n');
            out.append("targetFps=").append(GameNetworkOptimizer.getTargetFps()).append('\n');
            out.append("displayPatched=").append(patched).append('\n');
            out.append("summary=").append(describe()).append('\n');
            writer = new OutputStreamWriter(
                    new FileOutputStream(new File(dir, "mundo_display_profile.txt")),
                    StandardCharsets.UTF_8);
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

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class;
             c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
