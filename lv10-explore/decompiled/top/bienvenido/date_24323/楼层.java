/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import java.util.List;
import kotlin.Unit;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u697c\u5c42
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(List list, \u94f8\u9020 \u94f8\u90202) {
        \u94f8\u90202.\u8d4b\u80fd(list);
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block4: {
            if (\u6c34\u4f4d.\u8d4b\u80fd) {
                try {
                    List list = (List)objectArray[0];
                    if (list == null) break block4;
                    \u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u697c\u5c42.\u8d4b\u80fd(list, arg_0));
                }
                catch (Exception exception) {}
                return null;
            }
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

