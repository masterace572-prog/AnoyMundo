/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u4e0a\u62a5
extends \u89e6\u8fbe {
    public static final int \u8d4b\u80fd(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u6f0f\u6597(string);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            Object object2 = objectArray[0];
            object2 = object2 != null ? object2.toString() : null;
            if (!\u6c34\u4f4d.\u8d4b\u80fd) return method.invoke(object, objectArray);
            if (object2 == null) return method.invoke(object, objectArray);
            if ((object2 = (Integer)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u4e0a\u62a5.\u8d4b\u80fd((String)object2, arg_0))) == null) return method.invoke(object, objectArray);
        }
        catch (Exception exception) {
            return method.invoke(object, objectArray);
        }
        int n = ((Number)object2).intValue();
        if (n < 0) return method.invoke(object, objectArray);
        return n;
    }
}

