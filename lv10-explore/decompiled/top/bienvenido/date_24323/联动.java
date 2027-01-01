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

public final class \u8054\u52a8
extends \u89e6\u8fbe {
    public static final String \u8d4b\u80fd(IBinder iBinder, \u5e03\u5c40 \u5e03\u5c402) {
        return \u5e03\u5c402.\u7ed9\u5230(iBinder);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block3: {
            try {
                \u8054\u52a8 \u8054\u52a82 = (IBinder)objectArray[0];
                if (\u8054\u52a82 == null) break block3;
            }
            catch (Exception exception) {}
            return \u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8054\u52a8.\u8d4b\u80fd((IBinder)\u8054\u52a82, arg_0));
        }
        return method.invoke(object, objectArray);
    }
}

