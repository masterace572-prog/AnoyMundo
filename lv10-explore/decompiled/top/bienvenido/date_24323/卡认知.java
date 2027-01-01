/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.pm.ComponentInfo
 *  android.content.pm.ResolveInfo
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.functions.Function4
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.pm.ComponentInfo;
import android.content.pm.ResolveInfo;
import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public abstract class \u5361\u8ba4\u77e5
extends \u89e6\u8fbe {
    public static final ResolveInfo \u8d4b\u80fd(\u5361\u8ba4\u77e5 \u5361\u8ba4\u77e52, Object object, Object[] object2, \u94f8\u9020 \u94f8\u90202) {
        \u5361\u8ba4\u77e52 = \u5361\u8ba4\u77e52.\u6293\u624b();
        Object object3 = object2[1];
        object3 = object3 != null ? object3.toString() : null;
        object2 = object2[2];
        object2 = object2 instanceof Number ? ((Number)object2).intValue() : 0;
        return (ResolveInfo)\u5361\u8ba4\u77e52.invoke(\u94f8\u90202, object, object3, object2);
    }

    public abstract Function4 \u6293\u624b();

    public abstract Function1 \u8d4b\u80fd();

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        block5: {
            Object object3;
            Method method2;
            try {
                object2 = objectArray[0];
                object2 = object2 instanceof Intent ? (ResolveInfo)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5361\u8ba4\u77e5.\u8d4b\u80fd(this, object2, objectArray, arg_0)) : null;
                if (object2 != null) break block5;
                method2 = method;
                object3 = object;
                \u89e6\u8fbe.\u8d4b\u80fd(objectArray, 2);
            }
            catch (Exception exception) {
                return null;
            }
            object2 = (ResolveInfo)method2.invoke(object3, objectArray);
        }
        if (object2 == null) return null;
        \u6269\u5c55.\u8d4b\u80fd(((ComponentInfo)this.\u8d4b\u80fd().invoke((Object)object2)).applicationInfo);
        return object2;
    }
}

