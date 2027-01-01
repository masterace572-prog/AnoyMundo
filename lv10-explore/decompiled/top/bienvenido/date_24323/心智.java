/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.ResolveInfo
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.lang.invoke.LambdaMetafactory;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u5fc3\u667a {
    public static final ResolveInfo \u8d4b\u80fd(Intent intent, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u843d\u5730(intent, null, 0);
    }

    public static final ResolveInfo \u8d4b\u80fd(Intent intent, PackageManager packageManager) {
        return packageManager.resolveActivity(intent, 512);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ActivityInfo \u8d4b\u80fd(Intent var0) {
        try {
            if (!\u6c34\u4f4d.\u8d4b\u80fd) {
                return null;
            }
            if (\u6c34\u4f4d.\u6f0f\u6597) {
                v0 = (ResolveInfo)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(android.content.Intent top.bienvenido.date_24323.\u94f8\u9020 ), (Ltop/bienvenido/date_24323/\u94f8\u9020;)Landroid/content/pm/ResolveInfo;)((Intent)var0));
            }
            ** GOTO lbl-1000
        }
        catch (Exception v1) {
            return null;
        }
lbl10:
        // 2 sources

        while (true) {
            var0 = v0;
            ** GOTO lbl17
            break;
        }
lbl-1000:
        // 1 sources

        {
            v2 = var0;
        }
        {
            v0 = (ResolveInfo)\u98ce\u53e3.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(android.content.Intent android.content.pm.PackageManager ), (Landroid/content/pm/PackageManager;)Landroid/content/pm/ResolveInfo;)((Intent)v2));
            ** continue;
lbl17:
            // 1 sources

            if (var0 == null) return null;
            var0 = var0.activityInfo;
            if (var0 == null) return null;
        }
        {
            v3 = var0;
            v4 = v3;
            \u6269\u5c55.\u8d4b\u80fd(v3.applicationInfo);
        }
        return v4;
    }
}

