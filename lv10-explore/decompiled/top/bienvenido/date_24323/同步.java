/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u540c\u6b65
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] object, \u589e\u957f \u589e\u957f2) {
        Object object2 = (IInterface)object[0];
        object2 = object2 != null ? object2.asBinder() : null;
        Account account = (Account)object[1];
        Object object3 = object[2];
        object3 = object3 != null ? object3.toString() : null;
        IInterface iInterface = object2;
        Object[] objectArray = object;
        object = Boolean.TRUE;
        boolean bl = Intrinsics.areEqual((Object)objectArray[3], (Object)object);
        boolean bl2 = Intrinsics.areEqual((Object)objectArray[4], (Object)object);
        object2 = (Bundle)object[5];
        \u589e\u957f2.\u8d4b\u80fd((IBinder)iInterface, account, (String)object3, bl, bl2, (Bundle)object2);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u540c\u6b65.\u8d4b\u80fd(objectArray, arg_0));
    }
}

