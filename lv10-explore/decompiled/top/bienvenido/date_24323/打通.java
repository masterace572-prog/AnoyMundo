/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u964d\u7ea7;

public final class \u6253\u901a
extends \u89e6\u53d1 {
    public static final int \u8d4b\u80fd(Intent intent, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u6293\u624b(intent, \u6c34\u4f4d.\u95ed\u73af);
    }

    public static final void \u8d4b\u80fd(Intent intent) {
        \u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u6253\u901a.\u8d4b\u80fd(intent, arg_0));
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block7: {
            Intent intent;
            block8: {
                try {
                    if (!\u6c34\u4f4d.\u8d4b\u80fd) break block7;
                }
                catch (Exception exception) {}
                intent = (Intent)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, Intent.class);
                if (intent == null) break block7;
                if (intent.getPackage() != null) break block8;
                if (intent.getComponent() == null) break block7;
            }
            Intent intent2 = intent;
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u6253\u901a.\u8d4b\u80fd(intent2));
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

