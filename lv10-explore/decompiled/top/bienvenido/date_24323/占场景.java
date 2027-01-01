/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Pair
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.Pair;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5360\u573a\u666f
extends \u89e6\u8fbe {
    public final Function1 \u8d4b\u80fd;

    public \u5360\u573a\u666f(Function1 function1) {
        this.\u8d4b\u80fd = function1;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        \u6241\u5e73\u5316 \u6241\u5e73\u53162;
        try {
            \u6241\u5e73\u53162 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd;
            Object object2 = objectArray[0];
            int n = object2 != null ? object2.hashCode() : 0;
            \u6241\u5e73\u53162 = (Pair)\u6241\u5e73\u53162.\u8d4b\u80fd(n);
            if (\u6241\u5e73\u53162 == null) return method.invoke(object, objectArray);
        }
        catch (Throwable throwable) {
            return method.invoke(object, objectArray);
        }
        return this.\u8d4b\u80fd.invoke(\u6241\u5e73\u53162.getFirst());
    }
}

