/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.FunctionReferenceImpl
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import top.bienvenido.date_24323.\u4e0b\u8dea;
import top.bienvenido.date_24323.\u81f4\u656c;
import top.bienvenido.date_24323.\u8ba2\u9605;

public final class \u75db\u70b9
extends FunctionReferenceImpl
implements Function1 {
    public static final \u75db\u70b9 \u8d4b\u80fd = new \u75db\u70b9();

    public \u75db\u70b9() {
        super(1, \u81f4\u656c.class, "asInterface", "asInterface(Landroid/os/IBinder;)Ltop/bienvenido/mundo/IMundoContentService;", 0);
    }

    public final Object invoke(Object object) {
        \u75db\u70b9 \u75db\u70b92 = (IBinder)object;
        if (\u75db\u70b92 == null) {
            return null;
        }
        object = \u75db\u70b92.queryLocalInterface("MundoContentService");
        if (object != null && object instanceof \u8ba2\u9605) {
            return (\u8ba2\u9605)object;
        }
        return new \u4e0b\u8dea((IBinder)\u75db\u70b92);
    }
}

