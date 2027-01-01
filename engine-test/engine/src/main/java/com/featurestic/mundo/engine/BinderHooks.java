// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Installs the Java Binder proxies that make the Android framework believe the
 * guest package is running inside the host process.
 *
 * <ol>
 *   <li>{@code IActivityManager} -- redirects guest activities/services and
 *       grants storage permissions.</li>
 *   <li>{@code IActivityTaskManager} (API 29+) -- same, for task APIs.</li>
 *   <li>{@code IPackageManager} -- exposes virtual activity/package info and
 *       rewrites the guest's data directory.</li>
 * </ol>
 *
 * All framework classes are hidden APIs, so {@link HiddenApiExemptions} is
 * applied first and every lookup is reflective.
 */
public final class BinderHooks {

    private static final String TAG = "MundoBinder";
    private static volatile boolean sInstalled;
    private static volatile boolean sPmInstalled;

    private BinderHooks() {
    }

    public static synchronized void install(Activity stubActivity, String targetPackage,
                                            int userId) {
        PackageState.begin(stubActivity, targetPackage, userId);
        HiddenApiExemptions.exempt();
        if (!sInstalled) {
            installActivityManager();
            if (Build.VERSION.SDK_INT >= 29) {
                installActivityTaskManager();
            }
            sInstalled = true;
        }
        // PackageManager hooking can fail transiently on some ROMs/Android
        // versions (holders not ready on first bootstrap); retry on later
        // bootstraps instead of leaving the guest with the real
        // PackageManager for the whole process lifetime.
        if (!sPmInstalled) {
            sPmInstalled = installPackageManager(stubActivity);
        }
    }

    /** Applies host package identity fields to a ContextImpl / AttributionSource. */
    public static void applyHostIdentity(Context context) {
        PackageState.applyHostIdentity(context);
    }

    private static void installActivityManager() {
        try {
            String holderClass;
            String holderField;
            if (Build.VERSION.SDK_INT >= 26) {
                holderClass = "android.app.ActivityManager";
                holderField = "IActivityManagerSingleton";
            } else {
                holderClass = "android.app.ActivityManagerNative";
                holderField = "gDefault";
            }
            hookSingleton(holderClass, holderField, "android.app.IActivityManager");
        } catch (Throwable t) {
            Log.w(TAG, "IActivityManager hook failed", t);
        }
    }

    private static void installActivityTaskManager() {
        try {
            hookSingleton("android.app.ActivityTaskManager",
                    "IActivityTaskManagerSingleton", "android.app.IActivityTaskManager");
        } catch (Throwable t) {
            Log.w(TAG, "IActivityTaskManager hook failed", t);
        }
    }

    private static boolean installPackageManager(Activity stubActivity) {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object raw = null;
            try {
                Method getPackageManager = activityThread.getDeclaredMethod("getPackageManager");
                getPackageManager.setAccessible(true);
                raw = getPackageManager.invoke(null);
            } catch (Throwable ignored) {
            }
            Field sPackageManager = null;
            try {
                sPackageManager = activityThread.getDeclaredField("sPackageManager");
                sPackageManager.setAccessible(true);
                if (raw == null) {
                    raw = sPackageManager.get(null);
                }
            } catch (Throwable ignored) {
            }
            android.content.pm.PackageManager stubPm = stubActivity != null
                    ? stubActivity.getPackageManager() : null;
            if (raw == null && stubPm != null) {
                // Fallback for ROMs where ActivityThread holders are not
                // reachable yet: take the live IPackageManager behind the
                // stub activity's PackageManager instance.
                try {
                    Field mPM = stubPm.getClass().getDeclaredField("mPM");
                    mPM.setAccessible(true);
                    raw = mPM.get(stubPm);
                } catch (Throwable ignored) {
                }
            }
            if (raw == null) {
                Log.w(TAG, "hookPackageManager: raw PMS is null");
                return false;
            }
            try {
                if (raw != null && Proxy.isProxyClass(raw.getClass())
                        && Proxy.getInvocationHandler(raw) instanceof PackageManagerProxy) {
                    // Already hooked (retry path); avoid double-wrapping.
                    return true;
                }
            } catch (Throwable ignored) {
            }
            Class<?> iPm = Class.forName("android.content.pm.IPackageManager");
            Object proxy = Proxy.newProxyInstance(iPm.getClassLoader(),
                    new Class<?>[]{iPm}, new PackageManagerProxy(raw));
            // The global sPackageManager holder is authoritative: most
            // PackageManager instances read it at call time. Reporting
            // success from only the per-activity mPM fallback (a past
            // regression) leaves every other activity resolving against
            // the real PackageManager, which cannot see guest packages.
            boolean installed = false;
            if (sPackageManager != null) {
                try {
                    sPackageManager.set(null, proxy);
                    installed = true;
                } catch (Throwable ignored) {
                }
            }
            if (stubPm != null) {
                try {
                    Field mPM = stubPm.getClass().getDeclaredField("mPM");
                    mPM.setAccessible(true);
                    mPM.set(stubPm, proxy);
                } catch (Throwable ignored) {
                }
            }
            if (installed) {
                Log.i(TAG, "hookPackageManager: installed");
            } else {
                Log.w(TAG, "hookPackageManager: global holder did not accept the proxy");
            }
            return installed;
        } catch (Throwable t) {
            Log.e(TAG, "hookPackageManager failed", t);
            return false;
        }
    }

    private static void hookSingleton(String holderClassName, String fieldName,
                                      String interfaceName)
            throws Exception {
        Class<?> holder = Class.forName(holderClassName);
        Field field = holder.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object singleton = field.get(null);
        if (singleton == null) {
            return;
        }
        Class<?> singletonClass = Class.forName("android.util.Singleton");
        Field mInstance = singletonClass.getDeclaredField("mInstance");
        mInstance.setAccessible(true);
        Object raw = mInstance.get(singleton);
        if (raw == null) {
            Method get = singletonClass.getDeclaredMethod("get");
            get.setAccessible(true);
            raw = get.invoke(singleton);
        }
        if (raw == null) {
            Log.w(TAG, "Singleton " + holderClassName + "." + fieldName + " is null");
            return;
        }
        Class<?> iface = Class.forName(interfaceName);
        Object proxy = Proxy.newProxyInstance(iface.getClassLoader(),
                new Class<?>[]{iface}, new ActivityManagerProxy(raw));
        mInstance.set(singleton, proxy);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
