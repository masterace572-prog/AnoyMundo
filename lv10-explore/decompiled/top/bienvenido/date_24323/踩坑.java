/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u8e29\u5751
extends \u89e6\u8fbe {
    public final Function1 \u8d4b\u80fd;

    public \u8e29\u5751(Function1 function1) {
        this.\u8d4b\u80fd = function1;
    }

    public static final Unit \u8d4b\u80fd(Object[] objectArray, \u8e29\u5751 \u8e29\u57512, \u589e\u957f \u589e\u957f2) {
        Object object = (IInterface)objectArray[0];
        object = object != null ? object.asBinder() : null;
        \u8e29\u5751 \u8e29\u57513 = \u8e29\u57512;
        \u8e29\u57512 = (Account)objectArray[1];
        \u589e\u957f2.\u8d4b\u80fd((IBinder)object, (Account)\u8e29\u57512, (boolean)((Boolean)\u8e29\u57513.\u8d4b\u80fd.invoke((Object)objectArray)));
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8e29\u5751.\u8d4b\u80fd(objectArray, this, arg_0));
    }
}

