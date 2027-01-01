/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u7ec6\u5206
extends \u89e6\u53d1 {
    public static final ComponentName \u8d4b\u80fd(Intent intent, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u843d\u5730(intent, \u6c34\u4f4d.\u95ed\u73af);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Object object2;
        Intent intent;
        block5: {
            try {
                if (!\u6c34\u4f4d.\u8d4b\u80fd) return super.\u8d4b\u80fd(object, method, objectArray);
                intent = (Intent)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, Intent.class);
                if (intent == null) return super.\u8d4b\u80fd(object, method, objectArray);
                object2 = intent.getComponent();
                if (object2 != null && (object2 = object2.getPackageName()) != null) break block5;
            }
            catch (Exception exception) {
                return super.\u8d4b\u80fd(object, method, objectArray);
            }
            object2 = intent.getPackage();
        }
        if (Intrinsics.areEqual((Object)object2, (Object)\u98ce\u53e3.\u6293\u624b)) return super.\u8d4b\u80fd(object, method, objectArray);
        if ((intent = (ComponentName)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u7ec6\u5206.\u8d4b\u80fd(intent, arg_0))) == null) return super.\u8d4b\u80fd(object, method, objectArray);
        return intent;
    }
}

