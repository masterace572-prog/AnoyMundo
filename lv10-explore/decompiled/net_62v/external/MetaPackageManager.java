/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.PackageInfo
 *  android.content.pm.ResolveInfo
 */
package net_62v.external;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import java.util.Arrays;
import java.util.List;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class MetaPackageManager {
    @Deprecated
    public static void deleteAppCache(String string) {
    }

    @Deprecated
    public static void deleteAllAppCache() {
    }

    public static List<String> getInstalledInnerApps() {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b();
    }

    public static List<PackageInfo> getInstalledPackageInfos() {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(0);
    }

    public static List<ApplicationInfo> getInstalledApplicationInfos() {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(0);
    }

    public static boolean isAppInstalledAsInternal(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af(string);
    }

    public static ActivityInfo resolveIntentActivity(Intent intent) {
        intent = ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(intent, null, 0);
        if (intent != null) {
            return intent.activityInfo;
        }
        return null;
    }

    public static boolean isInnerAppInstalled(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u5bf9\u6807(string);
    }

    public static void waitForBackgroundScanner() {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6c89\u6dc0();
    }

    public static void uninstallAppFully(String string) {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(string, null);
    }

    public static PackageInfo getPackageInfo(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(string, 0);
    }

    public static ApplicationInfo getApplicationInfo(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(string, 0);
    }

    public static ActivityInfo getReceiverInfo(ComponentName componentName) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af(componentName);
    }

    public static void acquireObtainAppSplash() {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(0);
    }

    public static void acquireReleaseAppSplash() {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(1);
    }

    public static boolean isAppSplashExists(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(string);
    }

    public static PackageInfo getInnerAppPackageInfo(String string, int n) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(string, n);
    }

    public static Intent getLaunchIntentForPackage(Intent object) {
        ComponentName componentName;
        if ((object = MetaPackageManager.resolveIntentActivity(object)) == null) {
            return null;
        }
        Intent intent = new Intent();
        ComponentName componentName2 = componentName;
        Intent intent2 = object;
        object = intent2.packageName;
        componentName = new ComponentName((String)object, intent2.name);
        intent.setComponent(componentName2);
        intent.setAction("android.intent.action.MAIN");
        return intent;
    }

    public static String[] getInstalledUserName(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6c89\u6dc0(string);
    }

    public static void createEmptyUser(String string, String string2) {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u7ed9\u5230(string, string2);
    }

    /*
     * Exception decompiling
     */
    public static int[] getInstalledUserId(String var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 7[TRYBLOCK] [7 : 101->109)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static void createEmptyUserById(String string) {
        int[] nArray = MetaPackageManager.getInstalledUserId(string);
        int n = 0;
        while (true) {
            if (Arrays.binarySearch(nArray, n) < 0) break;
            ++n;
            continue;
            break;
        }
        try {
            MetaPackageManager.createEmptyUser(string, String.valueOf(n));
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static void createEmptyUser(String string, int n) {
        block3: {
            try {
                if (Arrays.binarySearch(MetaPackageManager.getInstalledUserId(string), n) >= 0) break block3;
            }
            catch (Exception exception) {}
            MetaPackageManager.createEmptyUser(string, String.valueOf(n));
            return;
        }
    }

    public static void cleanPackageDataAsUser(String string, String string2) {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(string, string2);
    }

    public static void cleanPackageDataAsUser(String string, int n) {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(string, String.valueOf(n));
    }

    public static List<ResolveInfo> queryIntentActivities(Intent intent, String string, int n) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u4e2d\u53f0(intent, string, n);
    }

    public static List<ResolveInfo> queryIntentReceivers(Intent intent, String string, int n) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(intent, string, n);
    }

    public static List<ResolveInfo> queryIntentProviders(Intent intent, String string, int n) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6f0f\u6597(intent, string, n);
    }

    public static List<ResolveInfo> queryIntentServices(Intent intent, String string, int n) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(intent, string, n);
    }

    public static ActivityInfo resolveActivityInfo(Intent intent) {
        intent = ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(intent, null, 131072);
        if (intent != null) {
            return intent.activityInfo;
        }
        return null;
    }

    public static ActivityInfo resolveActivityInfo(ComponentName componentName) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(componentName);
    }

    public static Intent getLaunchIntent(String string) {
        Intent intent;
        Intent intent2;
        Intent intent3 = intent2 = intent;
        intent3("android.intent.action.MAIN");
        intent3.addCategory("android.intent.category.INFO");
        intent.setPackage(string);
        \u4e0b\u6e38 \u4e0b\u6e382 = \u4e0b\u6e38.\u843d\u5730;
        ResolveInfo resolveInfo = ((\u94f8\u9020)\u4e0b\u6e382.\u8d4b\u80fd()).\u843d\u5730(intent2, null, 131072);
        if (resolveInfo == null) {
            Intent intent4 = intent2;
            intent4.removeCategory("android.intent.category.INFO");
            intent4.addCategory("android.intent.category.LAUNCHER");
            intent2.setPackage(string);
            resolveInfo = ((\u94f8\u9020)\u4e0b\u6e382.\u8d4b\u80fd()).\u843d\u5730(intent2, null, 131072);
        }
        if (resolveInfo == null) {
            return null;
        }
        Intent intent5 = intent2;
        intent2.setFlags(0x10000000);
        ActivityInfo activityInfo = resolveInfo.activityInfo;
        string = activityInfo.packageName;
        intent5.setClassName(string, activityInfo.name);
        return intent5;
    }

    public static boolean fixInternalAppAndReinstall(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(string);
    }

    public static void reloadAllApps() {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b((String)null);
    }
}

