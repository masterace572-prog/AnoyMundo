/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.bluetooth.IBluetoothManagerCallback
 */
package top.bienvenido.date_24323;

import android.bluetooth.IBluetoothManagerCallback;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u5bb9\u9519;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5bb9\u707e
extends \u89e6\u8fbe {
    public final /* synthetic */ \u515c\u5e95 \u8d4b\u80fd;
    public final /* synthetic */ \u89e6\u8fbe \u6293\u624b;

    public \u5bb9\u707e(\u515c\u5e95 \u515c\u5e952, \u89e6\u8fbe \u89e6\u8fbe2) {
        this.\u8d4b\u80fd = \u515c\u5e952;
        this.\u6293\u624b = \u89e6\u8fbe2;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block8: {
            Object object2;
            block9: {
                \u5bb9\u9519 \u5bb9\u95192;
                \u5bb9\u707e \u5bb9\u707e2;
                Object object3;
                try {
                    object3 = objectArray[0];
                    if (!(object3 instanceof IBluetoothManagerCallback)) break block8;
                    int n = 0;
                    object2 = this.\u8d4b\u80fd.get(object3);
                    if (object2 != null) break block9;
                    \u5bb9\u707e2 = this;
                }
                catch (Throwable throwable) {}
                object2 = \u5bb9\u95192;
                \u89e6\u8fbe \u89e6\u8fbe2 = this.\u6293\u624b;
                \u5bb9\u95192 = new \u5bb9\u9519((IBluetoothManagerCallback)object3, \u89e6\u8fbe2);
                \u5bb9\u707e2.\u8d4b\u80fd.put(object3, object2);
                // empty try
            }
            objectArray[n] = object2;
        }
        if ((object = method.invoke(object, objectArray)) == null) {
            return null;
        }
        return \u56f4\u7ed5.\u8d4b\u80fd(object, this.\u6293\u624b);
    }
}

