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

    // microG-style GMS identity: the container answers Play-services
    // version queries with a current version so guest availability checks
    // never raise "out of date / update Play services" dialogs.
    private static final String GMS_PACKAGE_NAME = "com.google.android.gms";
    private static final long GMS_VERSION_FLOOR = 240913000L;
    private final Object raw;

    public PackageManagerProxy(Object raw) {
        this.raw = raw;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();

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
                && GMS_PACKAGE_NAME.equals(args[0])) {
            // microG-style identity normalization for Play services only.
            // Real package data (including signatures) is preserved; only
            // the reported version is floored. If Play services is absent
            // on the device, fabricate minimal current-version info so
            // availability checks do not raise update dialogs.
            try {
                Object result = invokeRaw(method, args);
                normalizeGmsVersion(result);
                return result;
            } catch (PackageManager.NameNotFoundException e) {
                return fabricateGmsInfo(name);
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

    private static void normalizeGmsVersion(Object result) {
        try {
            if (result instanceof PackageInfo) {
                PackageInfo info = (PackageInfo) result;
                long current = info.getLongVersionCode();
                if (current < GMS_VERSION_FLOOR) {
                    setPackageVersionCode(info, GMS_VERSION_FLOOR);
                }
                if (info.applicationInfo != null) {
                    normalizeGmsApplicationVersion(info.applicationInfo);
                }
            } else if (result instanceof ApplicationInfo) {
                ApplicationInfo info = (ApplicationInfo) result;
                normalizeGmsApplicationVersion(info);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void normalizeGmsApplicationVersion(ApplicationInfo info) {
        try {
            if (getApplicationVersionCode(info) < GMS_VERSION_FLOOR) {
                setApplicationVersionCode(info, GMS_VERSION_FLOOR);
            }
            if (info.metaData != null
                    && info.metaData.containsKey("com.google.android.gms.version")) {
                info.metaData.putInt("com.google.android.gms.version",
                        (int) GMS_VERSION_FLOOR);
            }
        } catch (Throwable ignored) {
        }
    }

    // ApplicationInfo.versionCode is not exposed in the compile stubs;
    // the field exists on device, so access it reflectively.
    private static int getApplicationVersionCode(ApplicationInfo info) {
        try {
            return info.getClass().getField("versionCode").getInt(info);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void setApplicationVersionCode(ApplicationInfo info, long version) {
        try {
            info.getClass().getField("versionCode").setInt(info, (int) version);
        } catch (Throwable ignored) {
        }
    }

    private static void setPackageVersionCode(PackageInfo info, long version) {
        info.versionCode = (int) version;
        try {
            Field major = PackageInfo.class.getDeclaredField("versionCodeMajor");
            major.setAccessible(true);
            major.setInt(info, (int) (version >> 16));
        } catch (Throwable ignored) {
        }
    }

    private static Object fabricateGmsInfo(String methodName) {
        ApplicationInfo appInfo = new ApplicationInfo();
        appInfo.packageName = GMS_PACKAGE_NAME;
        setApplicationVersionCode(appInfo, GMS_VERSION_FLOOR);
        Bundle metaData = new Bundle();
        metaData.putInt("com.google.android.gms.version", (int) GMS_VERSION_FLOOR);
        appInfo.metaData = metaData;
        if ("getApplicationInfo".equals(methodName)) {
            return appInfo;
        }
        PackageInfo info = new PackageInfo();
        info.packageName = GMS_PACKAGE_NAME;
        setPackageVersionCode(info, GMS_VERSION_FLOOR);
        info.applicationInfo = appInfo;
        return info;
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
        File sandbox = MundoEngine.obtainAppDataDir(pkg, userId);
        info.dataDir = sandbox.getAbsolutePath();
        info.deviceProtectedDataDir = sandbox.getAbsolutePath();
        try {
            Field credential = findField(info.getClass(), "credentialProtectedDataDir");
            if (credential != null) {
                credential.setAccessible(true);
                credential.set(info, sandbox.getAbsolutePath());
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

    private static void applyImsdkMetadata(ApplicationInfo info) {
        if (info == null) {
            return;
        }
        ApplicationInfo guest = PackageState.guestApplicationInfo;
        Bundle merged = new Bundle();
        if (guest != null && guest.metaData != null) {
            merged.putAll(guest.metaData);
        }
        if (info.metaData != null) {
            merged.putAll(info.metaData);
        }
        merged.putBoolean("IMSDK_FACEBOOK_LOGIN_USING_WEB", true);
        merged.putBoolean("IMSDK_GOOGLE_CREDENTIALS_MANAGER_ENABLED", false);
        // Answer the bundled libraries' client-version meta-data with the
        // same current GMS version the container reports for Play
        // services itself, so availability comparisons never trip the
        // "out of date" path.
        merged.putInt("com.google.android.gms.version", (int) GMS_VERSION_FLOOR);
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
