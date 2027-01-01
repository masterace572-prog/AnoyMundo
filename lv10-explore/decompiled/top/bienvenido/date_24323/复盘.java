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

public final class \u590d\u76d8
extends \u89e6\u8fbe {
    public static final Account[] \u8d4b\u80fd(\u589e\u957f \u589e\u957f2) {
        return \u589e\u957f2.\u7ed9\u5230();
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Account[] accountArray = (Account[])\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(\u590d\u76d8::\u8d4b\u80fd);
        if (accountArray == null) {
            return new Account[0];
        }
        return accountArray;
    }
}

