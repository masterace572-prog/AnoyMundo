/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.IBinder;
import android.os.IInterface;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u8f93\u51fa
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] account, \u589e\u957f \u589e\u957f2) {
        Object object = (IInterface)account[0];
        object = object != null ? object.asBinder() : null;
        Account account2 = account;
        account = (Account)account2[1];
        \u589e\u957f2.\u8d4b\u80fd((IBinder)object, account, (String[])account2[2]);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8f93\u51fa.\u8d4b\u80fd(objectArray, arg_0));
    }
}

