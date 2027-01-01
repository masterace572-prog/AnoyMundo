/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.IServiceConnection
 *  android.content.Intent
 *  kotlin.collections.ArraysKt
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.IServiceConnection;
import android.content.Intent;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4ed8\u8d39;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u91cf\u5316
extends \u89e6\u53d1 {
    public static final int \u8d4b\u80fd(Intent intent, IServiceConnection iServiceConnection, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u6293\u624b(intent, iServiceConnection.asBinder(), \u6c34\u4f4d.\u95ed\u73af);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        try {
            if (\u6c34\u4f4d.\u8d4b\u80fd == false) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
            var4_4 = (Intent)\u89e6\u8fbe.\u8d4b\u80fd(var3_3, Intent.class);
            if (var4_4 == null) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        }
        catch (Throwable v0) {
            return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        }
        {
            var5_6 = var4_4.getComponent();
        }
        {
            if (var5_6 != null && (var5_6 = var5_6.getPackageName()) != null) ** GOTO lbl11
        }
        {
            var5_6 = var4_4.getPackage();
lbl11:
            // 2 sources

            if (Intrinsics.areEqual((Object)var5_6, (Object)\u98ce\u53e3.\u6293\u624b) != false) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        }
        {
            var6_8 = (IServiceConnection)\u89e6\u8fbe.\u8d4b\u80fd(var3_3, IServiceConnection.class);
            if (var6_8 != null && (var6_9 = (var6_8 = (Integer)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(android.content.Intent android.app.IServiceConnection top.bienvenido.date_24323.\u7b14\u82af ), (Ltop/bienvenido/date_24323/\u7b14\u82af;)Ljava/lang/Integer;)((Intent)var4_4, (IServiceConnection)var6_8))) != null ? var6_8.intValue() : -1) >= 0) {
                return var6_9;
            }
            if (var5_6 == null) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
            var5_7 = var5_6.hashCode();
            if (!\u4ed8\u8d39.\u8d4b\u80fd && ArraysKt.contains((int[])\u4ed8\u8d39.\u6293\u624b, (int)var5_7)) ** GOTO lbl-1000
        }
        if (var5_7 != -1115994113) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
lbl-1000:
        // 2 sources

        {
            if ((var4_5 = (var4_4 = var4_4.getAction()) != null ? var4_4.hashCode() : 0) == 1035177747) {
                v1 = 1;
                return v1;
            }
            v1 = 0;
            return v1;
        }
    }
}

