/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.lang.reflect.Method;
import java.util.List;
import top.bienvenido.date_24323.\u56de\u6d41;
import top.bienvenido.date_24323.\u660e\u786e;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u89e6\u70b9
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block6: {
            block7: {
                Object object2 = super.\u8d4b\u80fd(object, method, objectArray);
                try {
                    if (!\u6c34\u4f4d.\u8d4b\u80fd) break block6;
                }
                catch (Exception exception) {}
                object = \u660e\u786e.\u8d4b\u80fd(object2);
                if (object == null) break block6;
                Object object3 = object;
                \u56de\u6d41.\u8d4b\u80fd((List)object3, \u6c34\u4f4d.\u6293\u624b);
                if (!ParceledListSlice.class.isAssignableFrom(method.getReturnType())) break block7;
                return \u660e\u786e.\u8d4b\u80fd((List)object);
            }
            return object;
        }
        return object2;
    }
}

