/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;

public class \u89e6\u8fbe {
    public static Object \u8d4b\u80fd(Object[] objectArray, Class clazz) {
        for (Object object : objectArray) {
            if (!clazz.isInstance(object)) continue;
            return object;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(Object[] objectArray, int n) {
        long l;
        try {
            Object object = objectArray[n];
            if (object instanceof Integer) {
                objectArray[n] = ((Number)object).intValue() | 0x200;
                return;
            }
            if (!(object instanceof Long)) return;
            Object[] objectArray2 = objectArray;
            int n2 = n;
            l = ((Number)object).longValue();
        }
        catch (Exception exception) {
            return;
        }
        objectArray2[n2] = l | 0x200L;
    }

    public Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return method.invoke(object, objectArray);
    }
}

