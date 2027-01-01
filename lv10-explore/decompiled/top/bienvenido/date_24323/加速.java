/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.servertransaction.ClientTransaction
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.app.servertransaction.ClientTransaction;
import java.lang.reflect.Method;
import java.util.List;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public final class \u52a0\u901f
implements Function1 {
    public final \u81ea\u6d3d \u8d4b\u80fd;

    public \u52a0\u901f() {
        \u76ae\u5b9e \u76ae\u5b9e2;
        Method method = ClientTransaction.class.getDeclaredMethod("getCallbacks", \u4e0b\u6c89.\u6293\u624b);
        method.setAccessible(true);
        \u81ea\u6d3d \u81ea\u6d3d2 = \u76ae\u5b9e2;
        try {
            \u76ae\u5b9e2 = new \u76ae\u5b9e(method);
        }
        catch (Exception exception) {
            \u81ea\u6d3d2 = \u81ea\u6d3d.\u8d4b\u80fd;
        }
        this.\u8d4b\u80fd = \u81ea\u6d3d2;
    }

    public final Object invoke(Object object) {
        \u52a0\u901f \u52a0\u901f2 = \u52a0\u901f3;
        \u52a0\u901f \u52a0\u901f3 = (ClientTransaction)object;
        return (List)\u52a0\u901f2.\u8d4b\u80fd.\u8d4b\u80fd((Object)\u52a0\u901f3, new Object[0]);
    }
}

