/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Parcelable
 */
package top.bienvenido.date_24323;

import android.os.Parcelable;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u516c\u57df
extends \u89e6\u8fbe {
    public final \u89e6\u8fbe \u8d4b\u80fd;
    public final Class \u6293\u624b;
    public final Object \u4e2d\u53f0;

    public \u516c\u57df(\u89e6\u8fbe \u89e6\u8fbe2, Class clazz, Parcelable parcelable) {
        this.\u8d4b\u80fd = \u89e6\u8fbe2;
        this.\u6293\u624b = clazz;
        this.\u4e2d\u53f0 = parcelable;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object[] objectArray2 = objectArray;
        \u516c\u57df \u516c\u57df2 = this;
        \u516c\u57df \u516c\u57df3 = \u516c\u57df2;
        Class clazz = \u516c\u57df2.\u6293\u624b;
        Object object2 = \u516c\u57df3.\u4e2d\u53f0;
        int n = objectArray2.length;
        for (int i = 0; i < n; ++i) {
            try {
                if (!clazz.isInstance(objectArray[i])) continue;
            }
            catch (Exception exception) {}
            objectArray[i] = object2;
            break;
        }
        return this.\u8d4b\u80fd.\u8d4b\u80fd(object, method, objectArray);
    }
}

