/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.IBinder
 *  kotlin.collections.ArraysKt
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.IBinder;
import java.lang.reflect.Method;
import kotlin.collections.ArraysKt;
import top.bienvenido.date_24323.\u6536\u53e3;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u8d5b\u9053
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block6: {
            Object[] objectArray2;
            try {
                objectArray2 = method.getParameterTypes();
            }
            catch (Exception exception) {}
            int n = ArraysKt.lastIndexOf((Object[])objectArray2, IBinder.class);
            if (n < 0) break block6;
            int n2 = ArraysKt.indexOf((Object[])objectArray2, Intent.class);
            if (n2 < 0) break block6;
            Object[] objectArray3 = objectArray;
            int n3 = n2;
            Object[] objectArray4 = objectArray;
            int n4 = n;
            Intent intent = (Intent)objectArray[n2];
            objectArray3[n3] = \u6536\u53e3.\u8d4b\u80fd((IBinder)objectArray4[n4], intent);
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

