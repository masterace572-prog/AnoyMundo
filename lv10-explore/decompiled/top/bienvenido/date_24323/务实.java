/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u62c9\u65b0;
import top.bienvenido.date_24323.\u660e\u786e;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u52a1\u5b9e
extends \u89e6\u8fbe {
    public final Function2 \u8d4b\u80fd;

    public \u52a1\u5b9e(Function2 function2) {
        this.\u8d4b\u80fd = function2;
    }

    public static final List \u8d4b\u80fd(\u52a1\u5b9e \u52a1\u5b9e2, Object[] object, \u94f8\u9020 \u94f8\u90202) {
        \u52a1\u5b9e2 = \u52a1\u5b9e2.\u8d4b\u80fd;
        object = (object = object[0]) instanceof Number ? ((Number)object).intValue() : 0;
        return (List)\u52a1\u5b9e2.invoke(\u94f8\u90202, object);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        block9: {
            Object object3;
            block8: {
                block7: {
                    Object object4;
                    Method method2;
                    try {
                        method2 = method;
                        object4 = object;
                    }
                    catch (Exception exception) {}
                    object = \u660e\u786e.\u8d4b\u80fd(method2.invoke(object4, objectArray));
                    if (object != null) break block7;
                    object = Collections.EMPTY_LIST;
                }
                object3 = (List)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u52a1\u5b9e.\u8d4b\u80fd((\u52a1\u5b9e)object3, objectArray, arg_0));
                if (object3 != null) break block8;
                object3 = Collections.EMPTY_LIST;
                break block9;
            }
            object3 = CollectionsKt.plus((Collection)object, (Iterable)object3);
            if (!ParceledListSlice.class.isAssignableFrom(method.getReturnType())) return object3;
            return \u660e\u786e.\u8d4b\u80fd((List)object3);
        }
        if (ParceledListSlice.class.isAssignableFrom(method.getReturnType())) {
            object2 = \u62c9\u65b0.\u8d4b\u80fd;
            return object2;
        }
        object2 = Collections.EMPTY_LIST;
        return object2;
    }
}

