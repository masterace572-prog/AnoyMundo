/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.FunctionReferenceImpl
 *  kotlin.reflect.KMutableProperty1
 */
package top.bienvenido.date_24323;

import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KMutableProperty1;

public final class \u5b9a\u91cf
extends FunctionReferenceImpl
implements Function2 {
    public \u5b9a\u91cf(Object object) {
        super(2, object, KMutableProperty1.class, "set", "set(Ljava/lang/Object;Ljava/lang/Object;)V", 0);
    }

    public final Object invoke(Object object, Object object2) {
        \u5b9a\u91cf \u5b9a\u91cf2 = \u5b9a\u91cf3;
        \u5b9a\u91cf \u5b9a\u91cf3 = (ResolveInfo)object;
        object = (ServiceInfo)object2;
        ((KMutableProperty1)\u5b9a\u91cf2.receiver).set((Object)\u5b9a\u91cf3, object);
        return Unit.INSTANCE;
    }
}

