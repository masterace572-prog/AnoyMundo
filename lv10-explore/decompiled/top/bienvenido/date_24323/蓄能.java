/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.os.IBinder;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;

public final class \u84c4\u80fd
extends \u89e6\u53d1 {
    public static final boolean \u8d4b\u80fd(ComponentName componentName, IBinder iBinder, Integer n, \u7b14\u82af \u7b14\u82af2) {
        int n2 = n != null ? n : -1;
        return \u7b14\u82af2.\u8d4b\u80fd(componentName, iBinder, n2);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block8: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block8;
            }
            catch (Exception exception) {}
            Object[] objectArray2 = objectArray;
            Object[] objectArray3 = objectArray;
            Object object2 = (ComponentName)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, ComponentName.class);
            IBinder iBinder = (IBinder)\u89e6\u8fbe.\u8d4b\u80fd(objectArray3, IBinder.class);
            Integer n = (Integer)\u89e6\u8fbe.\u8d4b\u80fd(objectArray2, Integer.class);
            object2 = (Boolean)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u84c4\u80fd.\u8d4b\u80fd((ComponentName)object2, iBinder, n, arg_0));
            if (object2 == null) break block8;
            if (!((Boolean)object2).booleanValue()) break block8;
            return Boolean.TRUE;
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

