/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u964d\u7ea7;

public final class \u5171\u521b
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(IBinder iBinder, \u5e03\u5c40 \u5e03\u5c402) {
        \u5e03\u5c402.\u6f0f\u6597(iBinder);
        return Unit.INSTANCE;
    }

    public static final void \u8d4b\u80fd(IBinder iBinder) {
        \u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5171\u521b.\u8d4b\u80fd(iBinder, arg_0));
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        \u5171\u521b \u5171\u521b2 = (IBinder)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IBinder.class);
        if (\u5171\u521b2 != null) {
            \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u5171\u521b.\u8d4b\u80fd((IBinder)\u5171\u521b2));
        }
        return method.invoke(object, objectArray);
    }
}

