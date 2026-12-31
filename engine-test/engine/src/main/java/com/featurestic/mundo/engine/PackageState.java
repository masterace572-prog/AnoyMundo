// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Process;

import java.lang.reflect.Field;
import java.util.HashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Process-global state of the virtual package currently hosted in this
 * process. It is shared by the Binder proxies and the instrumentation layer.
 */
public final class PackageState {

    public static volatile Context hostContext;
    public static volatile String hostPackage = "";
    public static volatile String guestPackage = "";
    public static volatile int guestUserId;
    public static volatile ApplicationInfo guestApplicationInfo;
    public static volatile PackageInfo guestPackageInfo;

    /** ActivityInfo table parsed from the guest's AndroidManifest. */
    public static final HashMap<String, ActivityInfo> guestActivities = new HashMap<>();

    private PackageState() {
    }

    public static synchronized void begin(Activity stub, String targetPackage, int userId) {
        hostContext = stub.getApplicationContext() != null
                ? stub.getApplicationContext() : stub;
        hostPackage = stub.getPackageName();
        guestPackage = targetPackage != null ? targetPackage : "";
        guestUserId = userId;
    }

    /** Stores PackageInfo fetched during bootstrap and indexes its activities. */
    public static void updatePackageInfo(PackageInfo info) {
        if (info == null) {
            return;
        }
        guestPackageInfo = info;
        if (info.applicationInfo != null) {
            guestApplicationInfo = info.applicationInfo;
        }
        if (info.activities != null) {
            synchronized (guestActivities) {
                guestActivities.clear();
                for (ActivityInfo activity : info.activities) {
                    if (activity != null && activity.name != null) {
                        guestActivities.put(activity.name, activity);
                    }
                }
            }
        }
    }

    /**
     * Resolves ActivityInfo for the guest package. Unknown activities of the
     * guest are synthesized so that the framework can instantiate activities
     * that were not returned by the host PackageManager.
     */
    public static ActivityInfo findActivityInfo(ComponentName component) {
        if (component == null || guestPackage.isEmpty()) {
            return null;
        }
        String pkg = component.getPackageName();
        String className = component.getClassName();
        if (className == null || className.isEmpty()) {
            return null;
        }
        boolean isGuest = guestPackage.equals(pkg);
        ActivityInfo known;
        synchronized (guestActivities) {
            known = guestActivities.get(className);
        }
        if (known != null && (isGuest || hostPackage.equals(pkg))) {
            return known;
        }
        if (!isGuest) {
            return null;
        }
        ActivityInfo info = new ActivityInfo();
        info.packageName = guestPackage;
        info.name = className;
        info.applicationInfo = guestApplicationInfo;
        info.exported = true;
        info.enabled = true;
        return info;
    }

    public static boolean isGuestPackage(String packageName) {
        return packageName != null && packageName.equals(guestPackage);
    }

    /**
     * Rewrites ContextImpl identity fields so binder calls made through this
     * context carry the host package name instead of the guest package name.
     */
    public static void applyHostIdentity(Context context) {
        if (context == null || hostPackage.isEmpty()) {
            return;
        }
        try {
            Field opPackage = findField(context.getClass(), "mOpPackageName");
            if (opPackage != null) {
                opPackage.setAccessible(true);
                opPackage.set(context, hostPackage);
            }
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                Field attribution = findField(context.getClass(), "mAttributionSource");
                if (attribution != null) {
                    attribution.setAccessible(true);
                    patchAttributionSource(attribution.get(context));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Rewrites a framework {@code AttributionSource} when it still carries the
     * guest package name. Kept reflection-only so the class loads on API < 31.
     */
    public static void patchAttributionSource(Object source) {
        rewriteAttributionSource(source, false);
    }

    /**
     * Unconditionally rewrites an {@code AttributionSource} to the host package
     * and current UID. Used for GMS binder compatibility.
     */
    public static void rewriteAttributionSource(Object source) {
        rewriteAttributionSource(source, true);
    }

    private static void rewriteAttributionSource(Object source, boolean forcePackage) {
        if (source == null || hostPackage.isEmpty()
                || !"android.content.AttributionSource".equals(source.getClass().getName())) {
            return;
        }
        try {
            Object state = null;
            Field stateField = findField(source.getClass(), "mAttributionSourceState");
            if (stateField != null) {
                stateField.setAccessible(true);
                state = stateField.get(source);
            }
            Object target = state != null ? state : source;
            rewriteAttributionFields(target, forcePackage);
        } catch (Throwable ignored) {
        }
    }

    private static void rewriteAttributionFields(Object target, boolean forcePackage) {
        try {
            Field pkgField = findField(target.getClass(), "packageName");
            if (pkgField != null) {
                pkgField.setAccessible(true);
                Object current = pkgField.get(target);
                if (forcePackage || current == null || guestPackage.equals(current)) {
                    pkgField.set(target, hostPackage);
                }
            }
            Field uidField = findField(target.getClass(), "uid");
            if (uidField != null) {
                uidField.setAccessible(true);
                uidField.setInt(target, Process.myUid());
            }
        } catch (Throwable ignored) {
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
