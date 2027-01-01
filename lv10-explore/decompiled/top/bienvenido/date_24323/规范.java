/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ComponentInfo
 *  android.content.pm.ProviderInfo
 */
package top.bienvenido.date_24323;

import android.content.pm.ComponentInfo;
import android.content.pm.ProviderInfo;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u89c4\u8303
extends \u89e6\u8fbe {
    public static final ProviderInfo \u8d4b\u80fd(Object[] objectArray, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u7ed9\u5230(String.valueOf(objectArray[0]));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        \u89c4\u8303 \u89c4\u83032;
        block5: {
            Object object2;
            Method method2;
            \u89c4\u8303 \u89c4\u83033;
            try {
                \u89c4\u83033 = (ProviderInfo)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u89c4\u8303.\u8d4b\u80fd(objectArray, arg_0));
                if (\u89c4\u83033 != null) break block5;
            }
            catch (Exception exception) {
                return null;
            }
            {
                method2 = method;
                object2 = object;
                \u89e6\u8fbe.\u8d4b\u80fd(objectArray, 1);
            }
            {
                \u89c4\u83033 = (ProviderInfo)method2.invoke(object2, objectArray);
            }
        }
        if (\u89c4\u83033 == null) return null;
        {
            \u89c4\u8303 \u89c4\u83034 = \u89c4\u83033;
            \u89c4\u83032 = \u89c4\u83034;
            \u6269\u5c55.\u8d4b\u80fd(((ComponentInfo)\u89c4\u83034).applicationInfo);
        }
        return \u89c4\u83032;
    }
}

