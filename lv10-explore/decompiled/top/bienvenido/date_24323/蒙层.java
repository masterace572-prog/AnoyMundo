/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.functions.Function3
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u8499\u5c42
extends \u89e6\u8fbe {
    public static final Object \u8d4b\u80fd(\u8499\u5c42 \u8499\u5c422, Object object, Object[] object2, \u94f8\u9020 \u94f8\u90202) {
        \u8499\u5c422 = \u8499\u5c422.\u6293\u624b();
        object2 = (object2 = object2[1]) instanceof Number ? ((Number)object2).intValue() : 0;
        return \u8499\u5c422.invoke(\u94f8\u90202, object, object2);
    }

    public abstract Function3 \u6293\u624b();

    public abstract Function1 \u8d4b\u80fd();

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        block6: {
            Object object3;
            try {
                object2 = objectArray[0];
                if (!(object2 instanceof String)) return method.invoke(object, objectArray);
                if (Intrinsics.areEqual((Object)object2, (Object)\u98ce\u53e3.\u6293\u624b)) return method.invoke(object, objectArray);
                if (\u6c34\u4f4d.\u6f0f\u6597 || !Intrinsics.areEqual((Object)object2, (Object)\u6c34\u4f4d.\u6293\u624b)) break block6;
                \u89e6\u8fbe.\u8d4b\u80fd(objectArray, 1);
                object2 = method.invoke(object, objectArray);
                if (object2 == null) return null;
                object3 = object2;
                this.\u8d4b\u80fd().invoke(object2);
            }
            catch (Exception exception) {
                return method.invoke(object, objectArray);
            }
            return object3;
        }
        object2 = \u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8499\u5c42.\u8d4b\u80fd(this, object2, objectArray, arg_0));
        if (object2 == null) return method.invoke(object, objectArray);
        Object object4 = object2;
        this.\u8d4b\u80fd().invoke(object2);
        return object4;
    }
}

