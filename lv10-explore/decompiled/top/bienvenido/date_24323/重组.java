/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u91cd\u7ec4
extends \u89e6\u53d1 {
    public static final \u91cd\u7ec4 \u6293\u624b = new \u91cd\u7ec4();

    public static final Intent \u8d4b\u80fd(int n, Intent intent, \u5e03\u5c40 \u5e03\u5c402) {
        return \u5e03\u5c402.\u8d4b\u80fd((long)\u6c34\u4f4d.\u6c89\u6dc0 & 0xFFFFFFFFL | (long)n << 32 & 0xFFFFFFFF00000000L, intent);
    }

    /*
     * Unable to fully structure code
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        block21: {
            var4_4 = (Intent[])\u89e6\u8fbe.\u8d4b\u80fd(var3_3, Intent[].class);
            if (!\u6c34\u4f4d.\u8d4b\u80fd || var4_4 == null) break block21;
            v0 = var4_4;
            var5_5 = (Integer)var3_3[0];
            var7_7 = v0.length;
            for (var6_6 = 0; var6_6 < var7_7; ++var6_6) {
                block23: {
                    block22: {
                        try {
                            var8_8 = var4_4[var6_6];
                            if (var5_5 == 1 || var5_5 == 2 || var5_5 == 4 || var5_5 == 5) break block22;
                            var9_9 = null;
                            break block23;
                        }
                        catch (Exception v1) {}
                    }
                    var9_9 = (Intent)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(int android.content.Intent top.bienvenido.date_24323.\u5e03\u5c40 ), (Ltop/bienvenido/date_24323/\u5e03\u5c40;)Landroid/content/Intent;)((int)var5_5, (Intent)var8_8));
                }
                v2 = var9_9;
                v3 = var3_3;
                var10_11 = var3_3.length - 3;
                var11_12 = v3[var10_11];
                if (v2 == null) ** GOTO lbl38
                var4_4[var6_6] = var9_9;
                if (!(var11_12 instanceof Integer)) continue;
                v4 = var3_3;
                v5 = var10_11;
                v6 = ((Number)var11_12).intValue();
                v4[v5] = v6 & -67108865 | 0x3000000;
                continue;
lbl38:
                // 1 sources

                if (!\u62bd\u8c61.\u540c\u6b65) continue;
                if (!(var11_12 instanceof Integer)) continue;
                var9_10 = ((Number)var11_12).intValue();
                if (\u6253\u78e8.\u8d4b\u80fd(var9_10, 0x20000000)) continue;
                if (!\u6253\u78e8.\u8d4b\u80fd(var9_10, 0x2000000)) continue;
                if (var8_8.getComponent() != null) continue;
                if (var8_8.getPackage() != null) continue;
                v7 = var3_3;
                v8 = var10_11;
                v9 = ((Number)var11_12).intValue();
                v7[v8] = v9 & -33554433 | 0x5000000;
                continue;
                break;
            }
        }
        return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
    }
}

