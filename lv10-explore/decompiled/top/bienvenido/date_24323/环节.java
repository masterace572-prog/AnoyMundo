/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u56f0\u5c40;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u73af\u8282
extends \u89e6\u8fbe {
    public final /* synthetic */ Function1 \u8d4b\u80fd;
    public final /* synthetic */ \u56f0\u5c40 \u6293\u624b;

    public \u73af\u8282(Function1 function1, \u56f0\u5c40 \u56f0\u5c402) {
        this.\u8d4b\u80fd = function1;
        this.\u6293\u624b = \u56f0\u5c402;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block7: {
            block6: {
                try {
                    object = method.invoke(object, objectArray);
                    if (object == null) break block6;
                }
                catch (Exception exception) {}
                Function1 function1 = \u89e6\u8fbe2.\u8d4b\u80fd;
                Object object2 = object;
                \u89e6\u8fbe \u89e6\u8fbe2 = \u89e6\u8fbe2.\u6293\u624b;
                object = function1.invoke(object2);
                \u89e6\u8fbe \u89e6\u8fbe3 = \u89e6\u8fbe2;
                ((\u56f0\u5c40)\u89e6\u8fbe3).\u8d4b\u80fd = new \u79c1\u57df(object);
                return object;
                break block7;
            }
            return null;
        }
        return null;
    }
}

