/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u80cc\u4e66
extends \u89e6\u53d1 {
    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            if (!\u6c34\u4f4d.\u8d4b\u80fd) return super.\u8d4b\u80fd(object, method, objectArray);
            Object object2 = (ComponentName)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, ComponentName.class);
            object2 = object2 != null ? object2.getPackageName() : null;
            if (!Intrinsics.areEqual((Object)object2, (Object)\u6c34\u4f4d.\u6293\u624b)) return super.\u8d4b\u80fd(object, method, objectArray);
            return null;
        }
        catch (Exception exception) {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
    }
}

