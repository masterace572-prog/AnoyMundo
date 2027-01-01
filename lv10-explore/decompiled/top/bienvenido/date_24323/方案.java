/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.Bundle
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.Bundle;
import java.lang.reflect.Method;
import java.util.Map;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u65b9\u6848
extends \u89e6\u8fbe {
    public final Function1 \u8d4b\u80fd;

    public \u65b9\u6848(Function1 function1) {
        this.\u8d4b\u80fd = function1;
    }

    public static final boolean \u8d4b\u80fd(Object[] object, \u65b9\u6848 \u65b9\u68482, \u589e\u957f \u589e\u957f2) {
        Account account = (Account)object[0];
        Object object2 = object[1];
        object2 = object2 != null ? object2.toString() : null;
        \u65b9\u6848 \u65b9\u68483 = \u65b9\u68482;
        \u65b9\u68482 = (Bundle)object[2];
        object = (Map)\u65b9\u68483.\u8d4b\u80fd.invoke(object);
        return \u589e\u957f2.\u8d4b\u80fd(account, (String)object2, (Bundle)\u65b9\u68482, (Map)object);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return Intrinsics.areEqual((Object)\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u65b9\u6848.\u8d4b\u80fd(objectArray, this, arg_0)), (Object)Boolean.TRUE);
    }
}

