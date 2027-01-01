/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u5957\u8def
extends \u89e6\u53d1 {
    public static final boolean \u8d4b\u80fd(Object object, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u95ed\u73af(object.toString());
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            Object object2 = objectArray[0];
            if (object2 == null) return super.\u8d4b\u80fd(object, method, objectArray);
            if (Intrinsics.areEqual((Object)\u6c34\u4f4d.\u6293\u624b, (Object)object2)) {
                if (\u6c34\u4f4d.\u6f0f\u6597) return \u98ce\u53e3.\u6293\u624b;
            }
            if (!Intrinsics.areEqual((Object)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u5957\u8def.\u8d4b\u80fd(object2, arg_0)), (Object)Boolean.TRUE)) return super.\u8d4b\u80fd(object, method, objectArray);
            return \u98ce\u53e3.\u6293\u624b;
        }
        catch (Exception exception) {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
    }
}

