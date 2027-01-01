/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u586b\u5751
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] objectArray, \u589e\u957f \u589e\u957f2) {
        Object object = (IInterface)objectArray[0];
        object = object != null ? object.asBinder() : null;
        Object object2 = objectArray[1];
        object2 = object2 != null ? object2.toString() : null;
        Object object3 = objectArray[2];
        object3 = object3 != null ? object3.toString() : null;
        IInterface iInterface = object;
        objectArray = (String[])objectArray[3];
        boolean bl = Intrinsics.areEqual((Object)objectArray[4], (Object)Boolean.TRUE);
        object = (Bundle)objectArray[5];
        \u589e\u957f2.\u8d4b\u80fd((IBinder)iInterface, (String)object2, (String)object3, (String[])objectArray, bl, (Bundle)object);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u586b\u5751.\u8d4b\u80fd(objectArray, arg_0));
    }
}

