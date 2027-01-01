/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.android.internal.infra.AndroidFuture
 */
package top.bienvenido.date_24323;

import com.android.internal.infra.AndroidFuture;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u501f\u4e1c\u98ce
extends \u89e6\u8fbe {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            \u501f\u4e1c\u98ce \u501f\u4e1c\u98ce2 = (AndroidFuture)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, AndroidFuture.class);
            if (\u501f\u4e1c\u98ce2 == null) return null;
        }
        catch (Throwable throwable) {}
        \u501f\u4e1c\u98ce2.complete("true");
        return null;
    }
}

