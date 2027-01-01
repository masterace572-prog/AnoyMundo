/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityManager$RunningAppProcessInfo
 *  android.content.Context
 *  android.content.Intent
 */
package net_62v.external;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import java.util.List;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u653b\u575a;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.mundo.manifest.MundoSplashLauncher;

public final class MetaActivityManager {
    public static void launchAppWithSplash(Context context, String string) {
        MetaActivityManager.launchAppWithSplash(context, string, "0");
    }

    public static void launchAppWithSplash(Context context, String string, String string2) {
        if ((string = MetaActivityManager.obtainSplashLaunchIntent(string2, string, context)) != null) {
            string.addFlags(0x10000000);
            context.startActivity((Intent)string);
            return;
        }
    }

    public static Intent obtainSplashLaunchIntent(String string, Context context) {
        return MetaActivityManager.obtainSplashLaunchIntent("0", string, context);
    }

    public static void launchApp(String string) {
        MetaActivityManager.launchApp("0", string);
    }

    public static void launchActivityExistingAppProcess(String string) {
        MetaActivityManager.launchActivityExistingAppProcess(string, "0");
    }

    public static void launchActivityExistingAppProcess(String string, String string2) {
        ((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u6c89\u6dc0(string, string2);
    }

    public static void initialize(Context context) {
        \u653b\u575a.\u8d4b\u80fd = context;
    }

    public static boolean isAppRunning(String string) {
        return MetaActivityManager.isAppRunning(string, "0");
    }

    public static boolean isAppRunning(String string, String string2) {
        return ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u6f0f\u6597(string, string2);
    }

    public static void launchExistingApp(String string, String string2) {
        ((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u6c89\u6dc0(string, string2);
    }

    public static boolean isAppRunning(String string, int n) {
        return MetaActivityManager.isAppRunning(string, String.valueOf(n));
    }

    public static void killAllApps() {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af((String)null, (String)null);
    }

    public static void launchApp(int n, String string) {
        MetaActivityManager.launchApp(String.valueOf(n), string);
    }

    public static void launchApp(String string, String string2) {
        ((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u6c89\u6dc0(string2, string);
    }

    public static Intent obtainSplashLaunchIntent(int n, String string, Context context) {
        return MetaActivityManager.obtainSplashLaunchIntent(String.valueOf(n), string, context);
    }

    public static Intent obtainSplashLaunchIntent(String string, String string2, Context context) {
        if (!((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(string2)) {
            MetaActivityManager.launchApp(string, string2);
            return null;
        }
        if (((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(string2, string)) {
            return null;
        }
        Intent intent = new Intent(context, MundoSplashLauncher.class);
        intent.putExtra("mundo_base_string", string2);
        intent.putExtra("mundo_base_bundle", string);
        return intent;
    }

    public static void launchIntent(Intent intent) {
        MetaActivityManager.launchIntent(intent, "0");
    }

    public static void launchIntent(Intent intent, int n) {
        MetaActivityManager.launchIntent(intent, String.valueOf(n));
    }

    public static void launchIntent(Intent intent, String string) {
        ((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(intent, string);
    }

    public static void startService(Intent intent, String string) {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(intent, string);
    }

    public static void startService(Intent intent, int n) {
        MetaActivityManager.startService(intent, String.valueOf(n));
    }

    public static void killAppByPkg(String string) {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af(string, null);
    }

    public static int broadcastIntentAsUser(Intent intent, String string) {
        return ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u6293\u624b(intent, string);
    }

    public static int broadcastIntentAsUser(Intent intent, int n) {
        return MetaActivityManager.broadcastIntentAsUser(intent, String.valueOf(n));
    }

    public static void killAppByPkg(String string, String string2) {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af(string2, string);
    }

    public static void killAppByPkg(int n, String string) {
        MetaActivityManager.killAppByPkg(String.valueOf(n), string);
    }

    public static void acquirePreloadNextProcess() {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af();
    }

    public static List<ActivityManager.RunningAppProcessInfo> getRunningProcessInfo(String string) {
        return ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u6f0f\u6597(0);
    }

    public static void finishApplicationActivity(String string, String string2) {
        ((\u5e03\u5c40)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd()).\u843d\u5730(string, string2);
    }

    public static String[] getRunningAppInfoByPid(int n) {
        return ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u95ed\u73af(n);
    }

    public static void setAppProxyUri(String string) {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u5e73\u53f0(string);
    }

    public static void setAppProxyUri(String string, String string2, String string3) {
        ((\u7b14\u82af)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(string, string2, string3);
    }
}

