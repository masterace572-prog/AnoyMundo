/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u906e\u7f69
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(ComponentName componentName, Object[] object, \u94f8\u9020 \u94f8\u90202) {
        int n = (object = object[1]) instanceof Number ? ((Number)object).intValue() : 0;
        \u94f8\u90202.\u8d4b\u80fd(componentName, n);
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block4: {
            if (\u6c34\u4f4d.\u8d4b\u80fd) {
                try {
                    ComponentName componentName = (ComponentName)objectArray[0];
                    if (componentName == null) break block4;
                    \u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u906e\u7f69.\u8d4b\u80fd(componentName, objectArray, arg_0));
                }
                catch (Exception exception) {}
                return null;
            }
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

