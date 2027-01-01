/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u6c89\u6dc0
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] object, \u589e\u957f \u589e\u957f2) {
        Account account = (Account)object[0];
        Object object2 = object[1];
        object2 = object2 != null ? object2.toString() : null;
        object = object[2];
        object = object != null ? object.toString() : null;
        \u589e\u957f2.\u6293\u624b(account, (String)object2, (String)object);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u6c89\u6dc0.\u8d4b\u80fd(objectArray, arg_0));
    }
}

