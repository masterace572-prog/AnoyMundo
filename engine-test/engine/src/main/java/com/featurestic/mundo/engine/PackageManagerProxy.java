// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.util.Log;

import com.featurestic.mundo.core.MundoEngine;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Proxy for {@code IPackageManager}.
 *
 * <p>It exposes activities registered by the guest APK, hides nothing by
 * default and rewrites the guest package's data directory to its sandbox
 * before the framework creates the guest LoadedApk/Context.</p>
 */
public final class PackageManagerProxy implements InvocationHandler {

    private static final String TAG = "MundoBinder";
    private final Object raw;

    // Hot-path caches: the guest queries package info frequently, and the
    // sandbox path / credential field are process-constant, so resolve
    // them once instead of per call.
    private static final ConcurrentHashMap<String, String> sSandboxPaths =
            new ConcurrentHashMap<>();
    private static volatile Field sCredentialField;
    private static volatile boolean sCredentialFieldResolved;
    private static volatile Field sBundleMapField;
    private static volatile boolean sBundleMapResolved;

    public PackageManagerProxy(Object raw) {
        this.raw = raw;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();

        // Virtual-engine norm (and compiled-SDK behaviour): the guest is
        // granted permissions without system dialogs. Answering GRANTED
        // here is also what stops the framework from launching the
        // (white, system-styled) permission-controller UI into the game.
        if ("checkPermission".equals(name) && args != null && args.length > 1) {
            if (args[1] instanceof String
                    && PackageState.isGuestPackage((String) args[1])) {
                return PackageManager.PERMISSION_GRANTED;
            }
            if (args[1] instanceof Number
                    && PackageState.guestPackage != null
                    && !PackageState.guestPackage.isEmpty()) {
                return PackageManager.PERMISSION_GRANTED;
            }
        }
        if ("checkUidPermission".equals(name)
                && PackageState.guestPackage != null
                && !PackageState.guestPackage.isEmpty()) {
            return PackageManager.PERMISSION_GRANTED;
        }

        if (("getPackageInfo".equals(name) || "getApplicationInfo".equals(name))
                && args != null && args.length > 0 && args[0] instanceof String) {
            String pkg = (String) args[0];
            if (isHiddenSocialPackage(pkg)) {
                throw new PackageManager.NameNotFoundException(pkg);
            }
        }
        if ("resolveIntent".equals(name) && args != null && args.length > 0
                && args[0] instanceof Intent) {
            if (isHiddenSocialPackage(intentPackage((Intent) args[0]))) {
                return null;
            }
        }
        if ("getActivityInfo".equals(name) && args != null && args.length > 0
                && args[0] instanceof ComponentName) {
            String pkg = ((ComponentName) args[0]).getPackageName();
            if (isHiddenSocialPackage(pkg)) {
                throw new PackageManager.NameNotFoundException(pkg);
            }
        }

        if (("getPackageInfo".equals(name) || "getApplicationInfo".equals(name))
                && args != null && args.length > 0 && args[0] instanceof String
                && PackageState.isGuestPackage((String) args[0])) {
            try {
                Object result = invokeRaw(method, args);
                return rewriteResult(name, result);
            } catch (PackageManager.NameNotFoundException e) {
                // Archive APKs registered by path are not known to the system PMS.
                PackageInfo cached = PackageState.guestPackageInfo;
                if (cached == null) {
                    throw e;
                }
                if ("getPackageInfo".equals(name)) {
                    rewritePackageInfo(cached);
                    return cached;
                }
                if (cached.applicationInfo == null) {
                    throw e;
                }
                rewriteApplicationInfo(cached.applicationInfo);
                return cached.applicationInfo;
            }
        }

        if ("getActivityInfo".equals(name) && args != null && args.length > 0
                && args[0] instanceof ComponentName) {
            ComponentName component = (ComponentName) args[0];
            if (PackageState.isGuestPackage(component.getPackageName())) {
                ActivityInfo info = PackageState.findActivityInfo(component);
                if (info != null) {
                    return info;
                }
            }
        }

        if ("resolveIntent".equals(name) && args != null && args.length > 0
                && args[0] instanceof Intent) {
            ComponentName component = ((Intent) args[0]).getComponent();
            if (component != null && PackageState.isGuestPackage(component.getPackageName())) {
                ActivityInfo info = PackageState.findActivityInfo(component);
                if (info != null) {
                    ResolveInfo resolve = new ResolveInfo();
                    resolve.activityInfo = info;
                    resolve.match = 0x100000;
                    return resolve;
                }
            }
        }

        Object result = invokeRaw(method, args);
        if ("getPackageInfo".equals(name) && result instanceof PackageInfo) {
            rewritePackageInfo((PackageInfo) result);
        } else if ("getApplicationInfo".equals(name) && result instanceof ApplicationInfo) {
            rewriteApplicationInfo((ApplicationInfo) result);
        }
        return result;
    }

    private Object invokeRaw(Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(raw, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw cause != null ? cause : e;
        }
    }

    private Object rewriteResult(String name, Object result) {
        if ("getPackageInfo".equals(name) && result instanceof PackageInfo) {
            rewritePackageInfo((PackageInfo) result);
        } else if ("getApplicationInfo".equals(name) && result instanceof ApplicationInfo) {
            rewriteApplicationInfo((ApplicationInfo) result);
        }
        return result;
    }

    private void rewritePackageInfo(PackageInfo info) {
        if (info != null && info.packageName != null
                && info.packageName.equals(PackageState.guestPackage)) {
            rewriteApplicationInfo(info.applicationInfo);
        }
    }

    private void rewriteApplicationInfo(ApplicationInfo info) {
        if (info == null) {
            return;
        }
        if (!PackageState.isGuestPackage(info.packageName)) {
            if (PackageState.hostPackage.equals(info.packageName)) {
                applyImsdkMetadata(info);
            }
            return;
        }
        String pkg = PackageState.guestPackage;
        int userId = PackageState.guestUserId;
        String sandboxPath = sandboxPath(pkg, userId);
        info.dataDir = sandboxPath;
        info.deviceProtectedDataDir = sandboxPath;
        try {
            Field credential = credentialField(info.getClass());
            if (credential != null) {
                credential.set(info, sandboxPath);
            }
        } catch (Throwable ignored) {
        }
        MundoEngine.VirtualAppRecord record = MundoEngine.getAppRecord(pkg, userId);
        if (record != null && !record.hostLinked && record.sourceDir != null) {
            info.sourceDir = record.sourceDir;
            info.publicSourceDir = record.sourceDir;
        }
        if (record != null && record.nativeLibDir != null && !record.nativeLibDir.isEmpty()) {
            info.nativeLibraryDir = record.nativeLibDir;
        }
        applyImsdkMetadata(info);
    }

    private static String sandboxPath(String pkg, int userId) {
        String key = pkg + '|' + userId;
        String cached = sSandboxPaths.get(key);
        if (cached != null) {
            return cached;
        }
        String created = MundoEngine.obtainAppDataDir(pkg, userId).getAbsolutePath();
        sSandboxPaths.put(key, created);
        return created;
    }

    private static Field credentialField(Class<?> type) {
        Field field = sCredentialField;
        if (field != null || sCredentialFieldResolved) {
            return field;
        }
        synchronized (PackageManagerProxy.class) {
            if (sCredentialFieldResolved) {
                return sCredentialField;
            }
            Field found = findField(type, "credentialProtectedDataDir");
            if (found != null) {
                try {
                    found.setAccessible(true);
                } catch (Throwable ignored) {
                }
            }
            sCredentialField = found;
            sCredentialFieldResolved = true;
            return found;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> bundleMap(Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        Field field = sBundleMapField;
        if (field == null && !sBundleMapResolved) {
            synchronized (PackageManagerProxy.class) {
                if (!sBundleMapResolved) {
                    try {
                        Field found = Bundle.class.getDeclaredField("mMap");
                        found.setAccessible(true);
                        sBundleMapField = found;
                    } catch (Throwable ignored) {
                    }
                    sBundleMapResolved = true;
                    field = sBundleMapField;
                }
            }
        }
        if (field == null) {
            return null;
        }
        try {
            // Force unparcel so mMap is populated before we touch it.
            bundle.size();
            return (Map<String, Object>) field.get(bundle);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void applyImsdkMetadata(ApplicationInfo info) {
        if (info == null) {
            return;
        }
        ApplicationInfo guest = PackageState.guestApplicationInfo;
        // Fast path: mutate this call's own metadata Bundle in place. The
        // previous implementation copied both metadata maps into a fresh
        // Bundle on every PM call; games query package info often, and
        // that churn shows up as GC pressure on low-end devices. Falls
        // back to the copy-merge whenever the internal map is unreachable.
        try {
            if (info.metaData != null) {
                Map<String, Object> target = bundleMap(info.metaData);
                Map<String, Object> guestMap = guest != null
                        ? bundleMap(guest.metaData) : null;
                if (target != null && (guestMap != null
                        || guest == null || guest.metaData == null)) {
                    if (guestMap != null) {
                        for (Map.Entry<String, Object> entry : guestMap.entrySet()) {
                            if (!target.containsKey(entry.getKey())) {
                                target.put(entry.getKey(), entry.getValue());
                            }
                        }
                    }
                    target.put("IMSDK_FACEBOOK_LOGIN_USING_WEB", Boolean.TRUE);
                    target.put("IMSDK_GOOGLE_CREDENTIALS_MANAGER_ENABLED", Boolean.FALSE);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
        Bundle merged = new Bundle();
        if (guest != null && guest.metaData != null) {
            merged.putAll(guest.metaData);
        }
        if (info.metaData != null) {
            merged.putAll(info.metaData);
        }
        merged.putBoolean("IMSDK_FACEBOOK_LOGIN_USING_WEB", true);
        merged.putBoolean("IMSDK_GOOGLE_CREDENTIALS_MANAGER_ENABLED", false);
        info.metaData = merged;
    }

    private static boolean isHiddenSocialPackage(String pkg) {
        return "com.facebook.katana".equals(pkg)
                || "com.facebook.orca".equals(pkg)
                || "com.twitter.android".equals(pkg);
    }

    private static String intentPackage(Intent intent) {
        if (intent == null) {
            return null;
        }
        ComponentName component = intent.getComponent();
        return component != null ? component.getPackageName() : intent.getPackage();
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
