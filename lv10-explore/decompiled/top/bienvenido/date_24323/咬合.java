/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.SyncNotedAppOp
 */
package top.bienvenido.date_24323;

import android.app.SyncNotedAppOp;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u8d77\u98de;

public final class \u54ac\u5408
extends \u89e6\u53d1 {
    public final \u8d77\u98de \u6293\u624b;

    public \u54ac\u5408() {
        \u8d77\u98de \u8d77\u98de2;
        \u8d77\u98de \u8d77\u98de3 = \u8d77\u98de2;
        \u8d77\u98de2 = new \u8d77\u98de("mOpMode");
        v1.\u6293\u624b = \u8d77\u98de3;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            object = super.\u8d4b\u80fd(object, method, objectArray);
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block5;
            }
            catch (Exception exception) {}
            if (!(object instanceof SyncNotedAppOp)) break block5;
            Object object2 = object;
            \u8d77\u98de \u8d77\u98de2 = ((\u54ac\u5408)((Object)n)).\u6293\u624b;
            Integer n = 0;
            \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(object, (Object)n);
            return object2;
        }
        return object;
    }
}

