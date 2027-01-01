/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.content.Intent
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import java.util.ArrayList;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u5361\u70b9;
import top.bienvenido.date_24323.\u6c34\u51c6;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.manifest.MundoService$Companion$STUB;

public abstract class \u5361\u4f4d {
    public static final ArrayList \u95ed\u73af = new ArrayList();
    public final Function1 \u8d4b\u80fd;
    public final String \u6293\u624b;
    public Object \u4e2d\u53f0;

    public \u5361\u4f4d(Function1 function1, String string) {
        this.\u8d4b\u80fd = function1;
        this.\u6293\u624b = string;
        try {
            \u95ed\u73af.add(arg_0 -> \u5361\u4f4d.\u8d4b\u80fd(this, arg_0));
        }
        catch (Exception exception) {
            return;
        }
    }

    public static final Unit \u8d4b\u80fd(\u5361\u4f4d \u5361\u4f4d2, Bundle bundle) {
        if ((bundle = bundle.getBinder(\u5361\u4f4d2.\u6293\u624b)) != null) {
            Object object = \u5361\u4f4d2.\u8d4b\u80fd.invoke((Object)bundle);
            if (object != null) {
                \u6c34\u51c6 \u6c34\u51c62;
                \u6c34\u51c6 \u6c34\u51c63 = \u6c34\u51c62;
                \u6c34\u51c62 = new \u6c34\u51c6((IBinder)bundle, \u5361\u4f4d2);
                bundle.linkToDeath((IBinder.DeathRecipient)\u6c34\u51c63, 0);
            } else {
                object = null;
            }
            \u5361\u4f4d2.\u4e2d\u53f0 = object;
        }
        return Unit.INSTANCE;
    }

    public final Object \u8d4b\u80fd() {
        Object object = this.\u4e2d\u53f0;
        if (object == null) {
            \u5361\u70b9.\u8d4b\u80fd();
            return this.\u4e2d\u53f0;
        }
        return object;
    }

    public final Object \u8d4b\u80fd(Function1 function1) {
        try {
            return function1.invoke(\u5361\u4f4d2.\u8d4b\u80fd());
        }
        catch (Exception exception) {
            Intent intent;
            try {
                \u5361\u4f4d \u5361\u4f4d2 = \u98ce\u53e3.\u8d4b\u80fd;
            }
            catch (Exception exception2) {}
            function1 = intent;
            intent = new Intent((Context)\u5361\u4f4d2, MundoService$Companion$STUB.class);
            \u5361\u4f4d2.startService((Intent)function1);
            return null;
        }
    }
}

