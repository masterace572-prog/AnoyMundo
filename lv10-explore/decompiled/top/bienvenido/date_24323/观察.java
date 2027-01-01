/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u89c2\u5bdf
extends \u89e6\u8fbe {
    public static final String[] \u8d4b\u80fd(Object object, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u8d4b\u80fd((int[])object);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block7: {
            String[] stringArray;
            try {
                stringArray = objectArray[0];
            }
            catch (Exception exception) {}
            if (!\u6c34\u4f4d.\u8d4b\u80fd) break block7;
            if (!(stringArray instanceof int[])) break block7;
            stringArray = (String[])\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u89c2\u5bdf.\u8d4b\u80fd(stringArray, arg_0));
            if (stringArray == null) break block7;
            if (stringArray.length != 0) {
                return stringArray;
            }
        }
        return method.invoke(object, objectArray);
    }
}

