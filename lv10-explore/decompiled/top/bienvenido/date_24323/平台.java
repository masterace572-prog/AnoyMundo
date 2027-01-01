/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5e73\u53f0
extends \u89e6\u8fbe {
    public static final String \u8d4b\u80fd(Object[] objectArray, \u589e\u957f \u589e\u957f2) {
        return \u589e\u957f2.\u4e2d\u53f0((Account)objectArray[0]);
    }

    public static String \u8d4b\u80fd(Object[] objectArray) {
        return (String)\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5e73\u53f0.\u8d4b\u80fd(objectArray, arg_0));
    }
}

