/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import java.lang.invoke.LambdaMetafactory;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u592f\u5b9e {
    public static final \u592f\u5b9e \u8d4b\u80fd = new \u592f\u5b9e();
    public static \u6241\u5e73\u5316 \u6293\u624b = new \u6241\u5e73\u5316(0);

    public static final PackageInfo \u8d4b\u80fd(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u4e2d\u53f0(string, 1);
    }

    public static final PackageInfo \u8d4b\u80fd(String string, PackageManager packageManager) {
        return packageManager.getPackageInfo(string, 513);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u8d4b\u80fd() {
        try {
            block12: {
                this = \u6c34\u4f4d.\u6293\u624b;
                var1_1 = \u6c34\u4f4d.\u4e2d\u53f0;
                if (!\u6c34\u4f4d.\u6f0f\u6597) break block12;
                v0 = (PackageInfo)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(java.lang.String top.bienvenido.date_24323.\u94f8\u9020 ), (Ltop/bienvenido/date_24323/\u94f8\u9020;)Landroid/content/pm/PackageInfo;)((String)this));
                ** GOTO lbl14
            }
            v1 = this;
        }
        catch (Exception v2) {
            return;
        }
        v0 = (PackageInfo)\u98ce\u53e3.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(java.lang.String android.content.pm.PackageManager ), (Landroid/content/pm/PackageManager;)Landroid/content/pm/PackageInfo;)((String)v1));
lbl14:
        // 2 sources

        this = v0;
        if (this == null) return;
        this = this.activities;
        if (this.activities == null) return;
        v3 = this;
        v4 = this;
        var2_2 = v5;
        v5 = new \u6241\u5e73\u5316(this.length);
        var3_3 = v3[0].applicationInfo;
        \u6269\u5c55.\u8d4b\u80fd(var3_3);
        var5_5 = v4.length;
        for (var4_4 = 0; var4_4 < var5_5; ++var4_4) {
            var6_6 = this[var4_4];
            {
                if (!Intrinsics.areEqual((Object)var6_6.processName, (Object)var1_1) && (var6_6.flags & 1) == 0) continue;
                v6 = var2_2;
                v7 = var6_6;
                var7_7 = var6_6.name.hashCode();
                v7.applicationInfo = var3_3;
                v7.enabled = true;
                v8 = var7_7;
            }
            {
                v6.\u8d4b\u80fd(v8, var6_6);
            }
        }
        {
            \u592f\u5b9e.\u6293\u624b = var2_2;
            return;
        }
    }
}

