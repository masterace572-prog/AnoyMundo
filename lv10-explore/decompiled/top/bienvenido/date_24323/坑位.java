/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.IOnChecksumsReadyListener
 */
package top.bienvenido.date_24323;

import android.content.pm.IOnChecksumsReadyListener;
import java.lang.reflect.Method;
import java.util.Collections;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u5751\u4f4d
extends \u89e6\u53d1 {
    public static final boolean \u8d4b\u80fd(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u95ed\u73af(string);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        IOnChecksumsReadyListener iOnChecksumsReadyListener;
        boolean bl;
        Object object2;
        block7: {
            block6: {
                try {
                    object2 = objectArray[0];
                    if (object2 == null) break block6;
                }
                catch (Throwable throwable) {
                    return super.\u8d4b\u80fd(object, method, objectArray);
                }
                {
                    object2 = object2.toString();
                    break block7;
                }
            }
            object2 = null;
        }
        if (object2 == null) return super.\u8d4b\u80fd(object, method, objectArray);
        {
            object2 = (Boolean)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5751\u4f4d.\u8d4b\u80fd((String)object2, arg_0));
            bl = object2 != null ? (Boolean)object2 : false;
        }
        {
            if (!bl) return super.\u8d4b\u80fd(object, method, objectArray);
            iOnChecksumsReadyListener = (IOnChecksumsReadyListener)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IOnChecksumsReadyListener.class);
            if (iOnChecksumsReadyListener == null) return null;
        }
        {
            iOnChecksumsReadyListener.onChecksumsReady(Collections.EMPTY_LIST);
        }
        return null;
    }
}

