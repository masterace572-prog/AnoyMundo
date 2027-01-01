/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u5e55\u5e18
extends \u89e6\u53d1 {
    public static final int \u8d4b\u80fd(ComponentName componentName, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u8d4b\u80fd(componentName);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            Object object2;
            try {
                object2 = (ComponentName)objectArray[0];
                if (object2 == null) break block5;
            }
            catch (Exception exception) {}
            object2 = (Integer)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5e55\u5e18.\u8d4b\u80fd((ComponentName)object2, arg_0));
            if (object2 == null) break block5;
            int n = ((Number)object2).intValue();
            if (n < 0) break block5;
            return n;
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

