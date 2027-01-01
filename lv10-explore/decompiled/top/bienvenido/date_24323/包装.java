/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5305\u88c5
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] object, \u589e\u957f \u589e\u957f2) {
        Object object2 = (IInterface)object[0];
        object2 = object2 != null ? object2.asBinder() : null;
        object = (String)object[1];
        \u589e\u957f2.\u6293\u624b((IBinder)object2, (String)object, (String[])object[2]);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5305\u88c5.\u8d4b\u80fd(objectArray, arg_0));
    }
}

