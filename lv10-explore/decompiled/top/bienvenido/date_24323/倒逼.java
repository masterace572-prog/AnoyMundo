/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.AuthenticatorDescription
 */
package top.bienvenido.date_24323;

import android.accounts.AuthenticatorDescription;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5012\u903c
extends \u89e6\u8fbe {
    public static final AuthenticatorDescription[] \u8d4b\u80fd(\u589e\u957f \u589e\u957f2) {
        return \u589e\u957f2.\u843d\u5730();
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        AuthenticatorDescription[] authenticatorDescriptionArray = (AuthenticatorDescription[])\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(\u5012\u903c::\u8d4b\u80fd);
        if (authenticatorDescriptionArray == null) {
            return new AuthenticatorDescription[0];
        }
        return authenticatorDescriptionArray;
    }
}

