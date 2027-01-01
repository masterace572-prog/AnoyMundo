/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u6e17\u900f
extends \u89e6\u53d1 {
    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        try {
            object2 = objectArray[0];
        }
        catch (Exception exception) {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
        {
            if (Intrinsics.areEqual((Object)object2, (Object)59) || Intrinsics.areEqual((Object)object2, (Object)60)) return 0;
            if (!Intrinsics.areEqual((Object)object2, (Object)92)) return super.\u8d4b\u80fd(object, method, objectArray);
            return 0;
        }
    }
}

