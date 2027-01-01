/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u878d\u5408
extends \u89e6\u8fbe {
    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            if (!\u6c34\u4f4d.\u8d4b\u80fd || !\u6c34\u4f4d.\u6f0f\u6597) return method.invoke(object, objectArray);
            return null;
        }
        catch (Exception exception) {
            return null;
        }
    }
}

