/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.IServiceConnection
 */
package top.bienvenido.date_24323;

import android.app.IServiceConnection;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;

public final class \u5f15\u7206
extends \u89e6\u53d1 {
    public static final boolean \u8d4b\u80fd(IServiceConnection iServiceConnection, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u4e2d\u53f0(iServiceConnection.asBinder());
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block6: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block6;
            }
            catch (Throwable throwable) {}
            Object object2 = (IServiceConnection)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IServiceConnection.class);
            if (object2 == null) break block6;
            object2 = (Boolean)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5f15\u7206.\u8d4b\u80fd((IServiceConnection)object2, arg_0));
            if (object2 == null) break block6;
            if (!((Boolean)object2).booleanValue()) break block6;
            return Boolean.TRUE;
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

