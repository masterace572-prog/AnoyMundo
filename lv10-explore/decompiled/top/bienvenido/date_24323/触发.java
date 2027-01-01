/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u53d8\u8fc1;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u62c9\u65b0;

public class \u89e6\u53d1
extends \u53d8\u8fc1 {
    public static final \u6241\u5e73\u5316 \u8d4b\u80fd;

    static {
        \u6241\u5e73\u5316 \u6241\u5e73\u53162;
        int n = 11;
        Object object = TuplesKt.to((Object)String.class.hashCode(), (Object)"0");
        Pair pair = TuplesKt.to((Object)Long.TYPE.hashCode(), (Object)0L);
        Pair pair2 = TuplesKt.to((Object)Short.TYPE.hashCode(), (Object)0);
        Pair pair3 = TuplesKt.to((Object)Float.TYPE.hashCode(), (Object)Float.valueOf(0.0f));
        Pair pair4 = TuplesKt.to((Object)Character.TYPE.hashCode(), (Object)Character.valueOf('0'));
        Pair pair5 = TuplesKt.to((Object)Byte.TYPE.hashCode(), (Object)0);
        Pair pair6 = TuplesKt.to((Object)Integer.TYPE.hashCode(), (Object)0);
        Pair pair7 = TuplesKt.to((Object)Double.TYPE.hashCode(), (Object)0.0);
        Pair pair8 = TuplesKt.to((Object)Boolean.TYPE.hashCode(), (Object)Boolean.FALSE);
        Pair pair9 = TuplesKt.to((Object)List.class.hashCode(), (Object)Collections.EMPTY_LIST);
        Pair pair10 = TuplesKt.to((Object)ParceledListSlice.class.hashCode(), (Object)\u62c9\u65b0.\u8d4b\u80fd);
        Pair[] pairArray = new Pair[11];
        Pair[] pairArray2 = pairArray;
        pairArray[0] = object;
        pairArray[1] = pair;
        pairArray[2] = pair2;
        pairArray[3] = pair3;
        pairArray[4] = pair4;
        pairArray[5] = pair5;
        pairArray[6] = pair6;
        pairArray[7] = pair7;
        pairArray[8] = pair8;
        pairArray[9] = pair9;
        pairArray[10] = pair10;
        object = \u6241\u5e73\u53162;
        \u6241\u5e73\u53162 = new \u6241\u5e73\u5316(n);
        for (int i = 0; i < n; ++i) {
            Pair pair11 = pairArray2[i];
            int n2 = ((Number)pair11.getFirst()).intValue();
            ((\u6241\u5e73\u5316)object).\u8d4b\u80fd(n2, pair11.getSecond());
        }
        \u8d4b\u80fd = object;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
        catch (Throwable throwable) {
            Class<?> clazz = method.getReturnType();
            if (Intrinsics.areEqual(clazz, Void.TYPE)) return null;
            object = \u8d4b\u80fd.\u8d4b\u80fd(clazz.hashCode());
            if (object != null) return object;
            if ((clazz = clazz.getComponentType()) == null) return null;
            return Array.newInstance(clazz, 0);
        }
    }
}

