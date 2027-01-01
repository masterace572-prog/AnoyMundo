/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u57cb\u70b9
extends \u89e6\u8fbe {
    public static final boolean \u8d4b\u80fd(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u95ed\u73af(string);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        boolean bl;
        Object object2;
        block6: {
            block5: {
                try {
                    object2 = objectArray[0];
                    if (object2 == null) break block5;
                }
                catch (Exception exception) {
                    return method.invoke(object, objectArray);
                }
                {
                    object2 = object2.toString();
                    break block6;
                }
            }
            object2 = null;
        }
        if (object2 == null) return method.invoke(object, objectArray);
        {
            object2 = (Boolean)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u57cb\u70b9.\u8d4b\u80fd((String)object2, arg_0));
            bl = object2 != null ? (Boolean)object2 : false;
        }
        {
            if (!bl) return method.invoke(object, objectArray);
            objectArray[0] = \u98ce\u53e3.\u6293\u624b;
        }
        return method.invoke(object, objectArray);
    }
}

