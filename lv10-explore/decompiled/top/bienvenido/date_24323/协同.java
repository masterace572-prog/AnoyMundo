/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.os.IBinder;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u534f\u540c
extends \u89e6\u8fbe {
    public static final ComponentName \u8d4b\u80fd(IBinder iBinder, \u5e03\u5c40 \u5e03\u5c402) {
        return \u5e03\u5c402.\u8d4b\u80fd(iBinder);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block3: {
            try {
                \u534f\u540c \u534f\u540c2 = (IBinder)objectArray[0];
                if (\u534f\u540c2 == null) break block3;
            }
            catch (Exception exception) {}
            return \u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u534f\u540c.\u8d4b\u80fd((IBinder)\u534f\u540c2, arg_0));
        }
        return method.invoke(object, objectArray);
    }
}

