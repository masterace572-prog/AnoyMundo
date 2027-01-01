/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import java.util.List;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u660e\u786e;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u56e0\u5b50
extends \u89e6\u8fbe {
    public static final List \u8d4b\u80fd(Object[] object, \u5e03\u5c40 \u5e03\u5c402) {
        Object object2 = object[0];
        int n = object2 instanceof Number ? ((Number)object2).intValue() : 0;
        object = object[1];
        long l = object instanceof Number ? ((Number)object).intValue() : 0;
        return \u5e03\u5c402.\u8d4b\u80fd(l & 0xFFFFFFFFL | (long)n << 32 & 0xFFFFFFFF00000000L, \u6c34\u4f4d.\u6c89\u6dc0);
    }

    /*
     * Unable to fully structure code
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        block6: {
            block7: {
                try {
                    if (!\u6c34\u4f4d.\u8d4b\u80fd) break block6;
                }
lbl3:
                // 5 sources

                catch (Exception v0) {}
                this = (List)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(java.lang.Object[] top.bienvenido.date_24323.\u5e03\u5c40 ), (Ltop/bienvenido/date_24323/\u5e03\u5c40;)Ljava/util/List;)((Object[])var3_3));
                if (this == null) ** GOTO lbl16
                ** try [egrp 2[TRYBLOCK] [2 : 26->29)] { 
lbl8:
                // 1 sources

                if (!ParceledListSlice.class.isAssignableFrom(var2_2.getReturnType())) break block7;
                return \u660e\u786e.\u8d4b\u80fd(this);
                break block6;
            }
            return this;
        }
        return var2_2.invoke(var1_1, var3_3);
    }
}

