/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u5206\u53d1;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u52bf\u80fd
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block3: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block3;
            }
            catch (Exception exception) {}
            objectArray[1] = \u5206\u53d1.\u8d4b\u80fd(\u6c34\u4f4d.\u6293\u624b, String.valueOf(objectArray[1]));
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

