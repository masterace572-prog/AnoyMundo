/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u89e3\u8026
extends \u89e6\u8fbe {
    public final /* synthetic */ \u515c\u5e95 \u8d4b\u80fd;
    public final /* synthetic */ \u89e6\u8fbe \u6293\u624b;

    public \u89e3\u8026(\u515c\u5e95 \u515c\u5e952, \u89e6\u8fbe \u89e6\u8fbe2) {
        this.\u8d4b\u80fd = \u515c\u5e952;
        this.\u6293\u624b = \u89e6\u8fbe2;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block4: {
            Object object2;
            \u89e3\u8026 \u89e3\u80262;
            try {
                \u89e3\u80262 = this;
                object2 = objectArray[0];
            }
            catch (Exception exception) {}
            object2 = \u89e3\u80262.\u8d4b\u80fd.remove(object2);
            if (object2 == null) break block4;
            objectArray[0] = object2;
        }
        return this.\u6293\u624b.\u8d4b\u80fd(object, method, objectArray);
    }
}

