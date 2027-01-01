/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.database.IContentObserver
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.database.IContentObserver;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u723d\u70b9;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u8ba2\u9605;

public final class \u53cd\u54fa
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(IContentObserver iContentObserver, \u8ba2\u9605 \u8ba2\u96052) {
        \u8ba2\u96052.\u843d\u5730(iContentObserver.asBinder());
        return Unit.INSTANCE;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        IContentObserver iContentObserver;
        try {
            iContentObserver = (IContentObserver)objectArray[0];
            if (iContentObserver == null) return super.\u8d4b\u80fd(object, method, objectArray);
        }
        catch (Throwable throwable) {}
        \u723d\u70b9.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u53cd\u54fa.\u8d4b\u80fd(iContentObserver, arg_0));
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

