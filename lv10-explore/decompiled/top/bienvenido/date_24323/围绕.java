/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractCollection;
import java.util.Collection;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u5dee\u5f02\u5316;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u56f4\u7ed5 {
    public static final Object \u8d4b\u80fd(\u89e6\u8fbe \u89e6\u8fbe2, Object object, Object object2, Method method, Object[] objectArray) {
        if (objectArray == null) {
            objectArray = \u4e0b\u6c89.\u4e2d\u53f0;
        }
        return \u89e6\u8fbe2.\u8d4b\u80fd(object, method, objectArray);
    }

    public static Object \u8d4b\u80fd(Object clazz, \u89e6\u8fbe object) {
        object = (arg_0, arg_1, arg_2) -> \u56f4\u7ed5.\u8d4b\u80fd((\u89e6\u8fbe)object, clazz, arg_0, arg_1, arg_2);
        ClassLoader classLoader = clazz.getClass().getClassLoader();
        clazz = clazz.getClass();
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53162 = new \u5dee\u5f02\u5316(2);
        \u56f4\u7ed5.\u8d4b\u80fd(clazz, \u5dee\u5f02\u53162);
        return Proxy.newProxyInstance(classLoader, ((AbstractCollection)\u5dee\u5f02\u53162).toArray(\u4e0b\u6c89.\u6293\u624b), (InvocationHandler)object);
    }

    public static void \u8d4b\u80fd(Class clazz, \u5dee\u5f02\u5316 \u5dee\u5f02\u53162) {
        CollectionsKt.addAll((Collection)\u5dee\u5f02\u53162, (Object[])clazz.getInterfaces());
        clazz = clazz.getSuperclass();
        if (Object.class.equals(clazz)) {
            clazz = null;
        }
        if (clazz != null) {
            \u56f4\u7ed5.\u8d4b\u80fd(clazz, \u5dee\u5f02\u53162);
            return;
        }
    }
}

