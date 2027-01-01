/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u805a\u7126
extends \u89e6\u8fbe {
    public static final String \u8d4b\u80fd(Object[] account, \u589e\u957f \u589e\u957f2) {
        Account account2 = account;
        account = (Account)account2[0];
        Object object = account2[1];
        object = object != null ? object.toString() : null;
        return \u589e\u957f2.\u4e2d\u53f0(account, (String)object);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u805a\u7126.\u8d4b\u80fd(objectArray, arg_0));
    }
}

