/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import java.util.List;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u57fa\u56e0
extends \u89e6\u8fbe {
    public static final List \u8d4b\u80fd(Object[] object, \u5e03\u5c40 \u5e03\u5c402) {
        int n = (object = object[0]) instanceof Number ? ((Number)object).intValue() : 0;
        return \u5e03\u5c402.\u8d4b\u80fd((long)\u6c34\u4f4d.\u6c89\u6dc0 & 0xFFFFFFFFL | (long)n << 32 & 0xFFFFFFFF00000000L);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        if (\u6c34\u4f4d.\u8d4b\u80fd && (this = (List)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u57fa\u56e0.\u8d4b\u80fd(objectArray, arg_0))) != null) {
            return this;
        }
        return method.invoke(object, objectArray);
    }
}

