/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ProviderInfo
 *  android.content.pm.ResolveInfo
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.FunctionReferenceImpl
 *  kotlin.reflect.KMutableProperty1
 */
package top.bienvenido.date_24323;

import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KMutableProperty1;

public final class \u7cfb\u7edf
extends FunctionReferenceImpl
implements Function2 {
    public \u7cfb\u7edf(Object object) {
        super(2, object, KMutableProperty1.class, "set", "set(Ljava/lang/Object;Ljava/lang/Object;)V", 0);
    }

    public final Object invoke(Object object, Object object2) {
        \u7cfb\u7edf \u7cfb\u7edf2 = \u7cfb\u7edf3;
        \u7cfb\u7edf \u7cfb\u7edf3 = (ResolveInfo)object;
        object = (ProviderInfo)object2;
        ((KMutableProperty1)\u7cfb\u7edf2.receiver).set((Object)\u7cfb\u7edf3, object);
        return Unit.INSTANCE;
    }
}

