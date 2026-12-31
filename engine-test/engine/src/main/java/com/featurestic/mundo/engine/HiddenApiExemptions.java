// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.os.Build;

import com.featurestic.mundo.core.MundoNative;

import java.lang.reflect.Method;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Exempts this process from Android P+ hidden-API restrictions. */
public final class HiddenApiExemptions {

    private static volatile boolean sDone;

    private HiddenApiExemptions() {
    }

    public static synchronized void exempt() {
        if (sDone || Build.VERSION.SDK_INT < 28) {
            sDone = true;
            return;
        }
        if (MundoNative.isLoaded()) {
            try {
                if (MundoNative.nativeExemptHiddenApi()) {
                    sDone = true;
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Method forName = Class.class.getDeclaredMethod("forName", String.class);
            Method getDeclaredMethod = Class.class.getDeclaredMethod(
                    "getDeclaredMethod", String.class, Class[].class);
            Class<?> vmRuntime = (Class<?>) forName.invoke(null, "dalvik.system.VMRuntime");
            Method getRuntime = (Method) getDeclaredMethod.invoke(vmRuntime,
                    "getRuntime", new Class<?>[0]);
            Method setExemptions = (Method) getDeclaredMethod.invoke(vmRuntime,
                    "setHiddenApiExemptions", new Class<?>[]{String[].class});
            setExemptions.invoke(getRuntime.invoke(null), new Object[]{new String[]{"L"}});
            sDone = true;
        } catch (Throwable ignored) {
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
