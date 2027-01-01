/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u8fc1\u79fb;

public final class \u5206\u5c42
extends \u89e6\u53d1 {
    /*
     * Unable to fully structure code
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        block12: {
            block11: {
                block10: {
                    block9: {
                        try {
                            var4_4 = String.valueOf(var3_3[1]);
                        }
lbl3:
                        // 8 sources

                        catch (Exception v0) {}
                        ** try [egrp 1[TRYBLOCK] [1 : 9->12)] { 
lbl5:
                        // 1 sources

                        var5_5 = \u8fc1\u79fb.\u6293\u624b;
                        var6_6 = var4_4.hashCode();
                        if (\u753b\u997c.\u8d4b\u80fd(var5_5.\u8d4b\u80fd, var5_5.\u6293\u624b, var6_6) >= 0) break block9;
                        if (!StringsKt.startsWith$default((String)var4_4, (String)"com.google.android.", (boolean)false, (int)2, null)) break block10;
                    }
                    v1 = true;
                    break block11;
                }
                v1 = false;
            }
            if (!v1) break block12;
            "Assume application obtained permission state -> " + var4_4;
            return 0;
        }
        return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
    }
}

