/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IIntentReceiver
 *  android.content.IntentFilter
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.IIntentReceiver;
import android.content.IntentFilter;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u964d\u7ea7;

public final class \u6253\u5e73
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(IIntentReceiver iIntentReceiver, IntentFilter intentFilter, \u7b14\u82af \u7b14\u82af2) {
        int n = \u6c34\u4f4d.\u6c89\u6dc0;
        \u7b14\u82af2.\u8d4b\u80fd(n, iIntentReceiver.asBinder(), intentFilter);
        return Unit.INSTANCE;
    }

    public static final void \u8d4b\u80fd(IIntentReceiver iIntentReceiver, IntentFilter intentFilter) {
        \u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u6253\u5e73.\u8d4b\u80fd(iIntentReceiver, intentFilter, arg_0));
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block18: {
            int n;
            IntentFilter intentFilter;
            block19: {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block18;
                Object[] objectArray2 = objectArray;
                intentFilter = method.getParameterTypes();
                n = objectArray2.length - 1;
                if (!\u62bd\u8c61.\u54cd\u5e94) break block19;
                Object object2 = objectArray[n];
                if (!(object2 instanceof Integer)) break block19;
                if ((((Number)object2).intValue() & 2) != 0) break block19;
                if ((((Number)object2).intValue() & 4) != 0) break block19;
                Object[] objectArray3 = objectArray;
                int n2 = n;
                int n3 = ((Number)object2).intValue();
                objectArray3[n2] = n3 | 2;
            }
            while (n > 0) {
                int n4;
                block20: {
                    int n5 = n;
                    n4 = n5 + -1;
                    if (!Intrinsics.areEqual((Object)intentFilter[n5], String.class)) break block20;
                    objectArray[n] = null;
                    break;
                }
                n = n4;
            }
            try {
                intentFilter = (IntentFilter)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IntentFilter.class);
            }
            catch (Exception exception) {}
            IIntentReceiver iIntentReceiver = (IIntentReceiver)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, IIntentReceiver.class);
            if (intentFilter == null || iIntentReceiver == null) break block18;
            IIntentReceiver iIntentReceiver2 = iIntentReceiver;
            IntentFilter intentFilter2 = intentFilter;
            \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u6253\u5e73.\u8d4b\u80fd(iIntentReceiver2, intentFilter2));
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

