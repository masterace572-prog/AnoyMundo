/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.NotificationChannel
 */
package top.bienvenido.date_24323;

import android.app.NotificationChannel;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u5206\u53d1;
import top.bienvenido.date_24323.\u56de\u6d41;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u529b\u573a
extends \u89e6\u53d1 {
    public final int \u6293\u624b;

    public \u529b\u573a() {
        int n = \u62bd\u8c61.\u6c89\u6dc0 ? 3 : 1;
        this.\u6293\u624b = n;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block6: {
            int n;
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) {
                    return super.\u8d4b\u80fd(object, method, objectArray);
                }
            }
            catch (Exception exception) {
                break block6;
            }
            {
                n = ((\u529b\u573a)object2).\u6293\u624b;
                if (objectArray.length <= n) break block6;
            }
            {
                objectArray[n] = \u5206\u53d1.\u8d4b\u80fd(\u6c34\u4f4d.\u6293\u624b, String.valueOf(objectArray[n]));
            }
        }
        Object object2 = super.\u8d4b\u80fd(object, method, objectArray);
        if (object2 instanceof NotificationChannel) {
            \u56de\u6d41.\u8d4b\u80fd((NotificationChannel)object2, \u6c34\u4f4d.\u6293\u624b);
        }
        return object2;
    }
}

