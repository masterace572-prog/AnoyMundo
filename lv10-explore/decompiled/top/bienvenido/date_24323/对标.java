/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5bf9\u6807
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] objectArray, \u589e\u957f \u589e\u957f2) {
        Object object = (IInterface)objectArray[0];
        object = object != null ? object.asBinder() : null;
        Object object2 = objectArray[1];
        object2 = object2 != null ? object2.toString() : null;
        \u589e\u957f2.\u8d4b\u80fd((IBinder)object, (String)object2, Intrinsics.areEqual((Object)objectArray[2], (Object)Boolean.TRUE));
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5bf9\u6807.\u8d4b\u80fd(objectArray, arg_0));
    }
}

