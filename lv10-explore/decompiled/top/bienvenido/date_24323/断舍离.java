/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  com.android.internal.infra.AndroidFuture
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import com.android.internal.infra.AndroidFuture;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u65ad\u820d\u79bb
extends \u89e6\u8fbe {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            \u65ad\u820d\u79bb \u65ad\u820d\u79bb2 = (AndroidFuture)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, AndroidFuture.class);
            if (\u65ad\u820d\u79bb2 == null) return null;
        }
        catch (Throwable throwable) {}
        \u65ad\u820d\u79bb2.complete(new Intent("android.intent.action.MAIN"));
        return null;
    }
}

