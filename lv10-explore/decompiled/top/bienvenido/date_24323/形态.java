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
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u66dd\u5149;
import top.bienvenido.date_24323.\u8986\u76d6;

public final class \u5f62\u6001
extends FunctionReferenceImpl
implements Function1 {
    public static final \u5f62\u6001 \u8d4b\u80fd = new \u5f62\u6001();

    public \u5f62\u6001() {
        super(1, \u66dd\u5149.class, "asInterface", "asInterface(Landroid/os/IBinder;)Ltop/bienvenido/mundo/IMundoAccountManagerService;", 0);
    }

    public final Object invoke(Object object) {
        \u5f62\u6001 \u5f62\u60012 = (IBinder)object;
        if (\u5f62\u60012 == null) {
            return null;
        }
        object = \u5f62\u60012.queryLocalInterface("MundoAccountManagerService");
        if (object != null && object instanceof \u589e\u957f) {
            return (\u589e\u957f)object;
        }
        return new \u8986\u76d6((IBinder)\u5f62\u60012);
    }
}

