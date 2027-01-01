/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u62c9\u5347
extends \u89e6\u8fbe {
    public static final boolean \u8d4b\u80fd(Object[] objectArray, \u5e03\u5c40 \u5e03\u5c402) {
        return \u5e03\u5c402.\u95ed\u73af((IBinder)objectArray[0]);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Boolean bl = (Boolean)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u62c9\u5347.\u8d4b\u80fd(objectArray, arg_0));
        if (bl != null ? bl : false) {
            return Boolean.TRUE;
        }
        return method.invoke(object, objectArray);
    }
}

