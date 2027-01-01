/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u98ce\u53e3;

public class \u53d8\u8fc1
extends \u89e6\u8fbe {
    @Override
    public Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        if (\u6c34\u4f4d.\u8d4b\u80fd) {
            String string = \u6c34\u4f4d.\u6293\u624b;
            int n = objectArray.length;
            for (int i = 0; i < n; ++i) {
                if (!Intrinsics.areEqual((Object)string, (Object)objectArray[i])) continue;
                objectArray[i] = \u98ce\u53e3.\u6293\u624b;
            }
        }
        return method.invoke(object, objectArray);
    }
}

