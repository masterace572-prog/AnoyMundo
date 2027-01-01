/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.IBinder
 *  kotlin.collections.ArraysKt
 *  kotlin.jvm.internal.Ref$ObjectRef
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.IBinder;
import java.lang.reflect.Method;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.Ref;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u57fa\u77f3
extends \u89e6\u53d1 {
    public static final Intent[] \u8d4b\u80fd(Ref.ObjectRef objectRef, Intent[] intentArray, \u5e03\u5c40 \u5e03\u5c402) {
        return \u5e03\u5c402.\u8d4b\u80fd((IBinder)objectRef.element, intentArray, \u6c34\u4f4d.\u6c89\u6dc0);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        int n;
        Intent[] intentArray;
        Intent[] intentArray2;
        int n2;
        block12: {
            Intent[] intentArray3;
            if (!\u6c34\u4f4d.\u8d4b\u80fd) return super.\u8d4b\u80fd(object, method, objectArray);
            n2 = ArraysKt.indexOf((Object[])method.getParameterTypes(), IBinder.class);
            intentArray2 = intentArray3;
            try {
                block11: {
                    intentArray3 = new Ref.ObjectRef();
                    if (n2 >= 0) {
                        intentArray2.element = (IBinder)objectArray[n2];
                    }
                    intentArray = Intent[].class;
                    int n3 = objectArray.length;
                    for (n = 0; n < n3; ++n) {
                        if (!intentArray.isInstance(objectArray[n])) {
                            continue;
                        }
                        break block11;
                    }
                    n = -1;
                }
                if (n < 0) return super.\u8d4b\u80fd(object, method, objectArray);
            }
            catch (Exception exception) {
                return super.\u8d4b\u80fd(object, method, objectArray);
            }
            intentArray = (Intent[])objectArray[n];
            IBinder iBinder = new IBinder[1];
            intentArray2 = (Intent[])\u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u57fa\u77f3.\u8d4b\u80fd((Ref.ObjectRef)intentArray2, intentArray, arg_0));
            if (intentArray2 == null) return super.\u8d4b\u80fd(object, method, objectArray);
            if (intentArray2.length == 0) {
                return 0;
            }
            if ((iBinder = iBinder[0]) == null || n2 < 0) break block12;
            objectArray[n2] = iBinder;
        }
        objectArray[n] = intentArray2;
        if (intentArray2.length == intentArray.length) return super.\u8d4b\u80fd(object, method, objectArray);
        n2 = n + 1;
        if (!String[].class.isInstance(objectArray[n2])) return super.\u8d4b\u80fd(object, method, objectArray);
        objectArray[n2] = new String[intentArray2.length];
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

