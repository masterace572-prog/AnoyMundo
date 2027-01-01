/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.pm.ComponentInfo
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.pm.ComponentInfo;
import java.lang.reflect.Method;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u5171\u60c5
extends \u89e6\u8fbe {
    public final Function2 \u8d4b\u80fd;

    public \u5171\u60c5(Function2 function2) {
        this.\u8d4b\u80fd = function2;
    }

    public static final ComponentInfo \u8d4b\u80fd(\u5171\u60c5 \u5171\u60c52, Object object, \u94f8\u9020 \u94f8\u90202) {
        return (ComponentInfo)\u5171\u60c52.\u8d4b\u80fd.invoke((Object)\u94f8\u90202, object);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        Object object3;
        block7: {
            try {
                object3 = objectArray[0];
                if (!(object3 instanceof ComponentName)) return method.invoke(object, objectArray);
                String string = ((ComponentName)object3).getPackageName();
                if (Intrinsics.areEqual((Object)string, (Object)\u98ce\u53e3.\u6293\u624b)) return method.invoke(object, objectArray);
                if (\u6c34\u4f4d.\u6f0f\u6597 || !Intrinsics.areEqual((Object)string, (Object)\u6c34\u4f4d.\u6293\u624b)) break block7;
                \u89e6\u8fbe.\u8d4b\u80fd(objectArray, 1);
                object2 = method.invoke(object, objectArray);
                if (object2 == null) return null;
            }
            catch (Exception exception) {
                return method.invoke(object, objectArray);
            }
            Object object4 = object2;
            Object object5 = object4;
            \u6269\u5c55.\u8d4b\u80fd(((ComponentInfo)object4).applicationInfo);
            return object5;
        }
        object2 = (ComponentInfo)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5171\u60c5.\u8d4b\u80fd((\u5171\u60c5)object2, object3, arg_0));
        if (object2 == null) return method.invoke(object, objectArray);
        \u5171\u60c5 \u5171\u60c52 = object2;
        \u5171\u60c5 \u5171\u60c53 = \u5171\u60c52;
        \u6269\u5c55.\u8d4b\u80fd(((ComponentInfo)\u5171\u60c52).applicationInfo);
        return \u5171\u60c53;
    }
}

