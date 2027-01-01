/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u4e2d\u53f0
extends \u89e6\u8fbe {
    public static final boolean \u8d4b\u80fd(Object[] objectArray, \u589e\u957f \u589e\u957f2) {
        return \u589e\u957f2.\u8d4b\u80fd((Account)objectArray[0]);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return Intrinsics.areEqual((Object)\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u4e2d\u53f0.\u8d4b\u80fd(objectArray, arg_0)), (Object)Boolean.TRUE);
    }
}

