/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u76d1\u63a7
extends \u89e6\u8fbe {
    public static final String[] \u8d4b\u80fd(Object object, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u6c89\u6dc0(((Number)object).intValue());
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        String[] stringArray;
        try {
            stringArray = objectArray[0];
            if (!\u6c34\u4f4d.\u8d4b\u80fd) return method.invoke(object, objectArray);
            if (!(stringArray instanceof Integer)) return method.invoke(object, objectArray);
            if (Intrinsics.areEqual((Object)stringArray, (Object)\u98ce\u53e3.\u4e2d\u53f0)) {
                return new String[]{\u6c34\u4f4d.\u6293\u624b};
            }
        }
        catch (Exception exception) {
            return method.invoke(object, objectArray);
        }
        {
            stringArray = (String[])\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u76d1\u63a7.\u8d4b\u80fd(stringArray, arg_0));
            if (stringArray == null) return method.invoke(object, objectArray);
        }
        {
            if (stringArray.length != 0) return stringArray;
            return method.invoke(object, objectArray);
        }
    }
}

