/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.ResolveInfo
 *  android.os.Debug
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Debug;
import java.util.List;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u84dd\u6d77 {
    public static final ResolveInfo \u8d4b\u80fd(Intent intent, PackageManager packageManager) {
        return packageManager.resolveActivity(intent, 0);
    }

    public static final ApplicationInfo \u8d4b\u80fd(String string, PackageManager packageManager) {
        return packageManager.getApplicationInfo(string, 512);
    }

    public static ActivityInfo \u8d4b\u80fd(Intent intent, String string) {
        \u8fb9\u754c \u8fb9\u754c2 = \u8fb9\u754c.\u6293\u624b;
        \u8fb9\u754c2.getClass();
        intent = \u8fb9\u754c.\u4e2d\u53f0.containsKey(string) ? (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(\u8fb9\u754c2.\u4e2d\u53f0(intent, null, 0))) : (ResolveInfo)\u98ce\u53e3.\u8d4b\u80fd(arg_0 -> \u84dd\u6d77.\u8d4b\u80fd(intent, arg_0));
        if (intent != null) {
            return intent.activityInfo;
        }
        return null;
    }

    public static ActivityInfo \u8d4b\u80fd(String string) {
        ActivityInfo activityInfo;
        Intent intent = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER").setPackage(string);
        if (Debug.isDebuggerConnected()) {
            intent.setPackage("com.android.vending");
        }
        if ((activityInfo = \u84dd\u6d77.\u8d4b\u80fd(intent, string)) == null) {
            Intent intent2 = intent;
            intent2.removeCategory("android.intent.category.LAUNCHER");
            return \u84dd\u6d77.\u8d4b\u80fd(intent2.addCategory("android.intent.category.INFO"), string);
        }
        return activityInfo;
    }

    public static int \u8d4b\u80fd(String string, boolean bl) {
        string = bl ? \u8fb9\u754c.\u6293\u624b.\u6293\u624b(string, 0) : (ApplicationInfo)\u98ce\u53e3.\u8d4b\u80fd(arg_0 -> \u84dd\u6d77.\u8d4b\u80fd(string, arg_0));
        if (string != null) {
            return ((ApplicationInfo)string).uid;
        }
        return -1;
    }
}

