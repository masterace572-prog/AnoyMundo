/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractCollection;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u5dee\u5f02\u5316;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u51fa\u51fb
implements InvocationHandler {
    public static final \u56f4\u7ed5 \u843d\u5730 = new \u56f4\u7ed5();
    public final \u6241\u5e73\u5316 \u8d4b\u80fd = new \u6241\u5e73\u5316(0);
    public final Object \u6293\u624b;
    public final \u89e6\u8fbe \u4e2d\u53f0;
    public final Object \u95ed\u73af;

    public \u51fa\u51fb(Object clazz, \u89e6\u8fbe \u89e6\u8fbe2) {
        this.\u4e2d\u53f0 = \u89e6\u8fbe2;
        this.\u6293\u624b = clazz;
        ClassLoader classLoader = clazz.getClass().getClassLoader();
        clazz = clazz.getClass();
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53162 = new \u5dee\u5f02\u5316(2);
        \u56f4\u7ed5.\u8d4b\u80fd(clazz, \u5dee\u5f02\u53162);
        this.\u95ed\u73af = Proxy.newProxyInstance(classLoader, ((AbstractCollection)\u5dee\u5f02\u53162).toArray(\u4e0b\u6c89.\u6293\u624b), (InvocationHandler)this);
    }

    public final void \u8d4b\u80fd(int[] nArray, \u89e6\u8fbe \u89e6\u8fbe2) {
        for (int n : nArray) {
            this.\u8d4b\u80fd.\u8d4b\u80fd(n, \u89e6\u8fbe2);
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object invoke(Object object, Method method, Object[] objectArray) {
        Object object2;
        InvocationTargetException invocationTargetException2;
        block5: {
            block4: {
                try {
                    object = method.getName();
                    object = (\u89e6\u8fbe)((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(((String)object).hashCode());
                    if (object != null) break block4;
                }
                catch (InvocationTargetException invocationTargetException2) {
                    break block5;
                }
                object = ((\u51fa\u51fb)object3).\u4e2d\u53f0;
            }
            Object object3 = ((\u51fa\u51fb)object3).\u6293\u624b;
            if (objectArray != null) return ((\u89e6\u8fbe)object).\u8d4b\u80fd(object3, method, objectArray);
            objectArray = \u4e0b\u6c89.\u4e2d\u53f0;
            return ((\u89e6\u8fbe)object).\u8d4b\u80fd(object3, method, objectArray);
        }
        object = invocationTargetException2.getCause();
        if (object == null) {
            throw object2;
        }
        object2 = object;
        throw object2;
    }
}

