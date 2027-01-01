/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u53d8\u8fc1;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u63a8\u5e7f
extends \u53d8\u8fc1 {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
        catch (Exception exception) {
            Class<?> clazz = method.getReturnType();
            if (!clazz.isPrimitive()) return null;
            if (Intrinsics.areEqual((Object)clazz, Void.TYPE)) return null;
            object = \u89e6\u53d1.\u8d4b\u80fd.\u8d4b\u80fd(clazz.hashCode());
            if (object != null) return object;
            if ((clazz = clazz.getComponentType()) == null) return null;
            return Array.newInstance(clazz, 0);
        }
    }
}

