/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u53d1\u529b
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block5;
            }
            catch (Exception exception) {}
            Object object2 = objectArray[0];
            if (object2 == null) break block5;
            if (!object2.getClass().isArray()) break block5;
            return new int[Array.getLength(object2)];
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

