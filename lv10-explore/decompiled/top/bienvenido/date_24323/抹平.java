/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IIntentReceiver
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.content.IIntentReceiver;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u964d\u7ea7;

public final class \u62b9\u5e73
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(IIntentReceiver iIntentReceiver, \u7b14\u82af \u7b14\u82af2) {
        \u7b14\u82af2.\u6293\u624b(iIntentReceiver.asBinder());
        return Unit.INSTANCE;
    }

    public static final void \u8d4b\u80fd(IIntentReceiver iIntentReceiver) {
        \u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u62b9\u5e73.\u8d4b\u80fd(iIntentReceiver, arg_0));
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block5;
            }
            catch (Exception exception) {}
            IIntentReceiver iIntentReceiver = (IIntentReceiver)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IIntentReceiver.class);
            if (iIntentReceiver == null) break block5;
            IIntentReceiver iIntentReceiver2 = iIntentReceiver;
            \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u62b9\u5e73.\u8d4b\u80fd(iIntentReceiver2));
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

