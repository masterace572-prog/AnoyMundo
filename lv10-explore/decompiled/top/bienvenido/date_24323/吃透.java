/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.AttributionSourceState
 */
package top.bienvenido.date_24323;

import android.content.AttributionSourceState;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u5403\u900f
extends \u89e6\u53d1 {
    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        try {
            AttributionSourceState attributionSourceState;
            if (\u62bd\u8c61.\u5bf9\u9f50 && (attributionSourceState = (AttributionSourceState)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, AttributionSourceState.class)) != null) {
                attributionSourceState.packageName = \u98ce\u53e3.\u6293\u624b;
                return super.\u8d4b\u80fd(object, method, objectArray);
            }
            if (!(objectArray[2] instanceof String)) return super.\u8d4b\u80fd(object, method, objectArray);
            objectArray[2] = \u98ce\u53e3.\u6293\u624b;
        }
        finally {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
    }
}

