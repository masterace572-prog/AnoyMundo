/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.res.ObbInfo
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.FunctionReferenceImpl
 *  kotlin.reflect.KMutableProperty1
 */
package top.bienvenido.date_24323;

import android.content.res.ObbInfo;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KMutableProperty1;

public final class \u7ed3\u6784\u5316
extends FunctionReferenceImpl
implements Function2 {
    public \u7ed3\u6784\u5316(Object object) {
        super(2, object, KMutableProperty1.class, "set", "set(Ljava/lang/Object;Ljava/lang/Object;)V", 0);
    }

    public final Object invoke(Object object, Object object2) {
        \u7ed3\u6784\u5316 \u7ed3\u6784\u53162 = \u7ed3\u6784\u53163;
        \u7ed3\u6784\u5316 \u7ed3\u6784\u53163 = (ObbInfo)object;
        object = (String)object2;
        ((KMutableProperty1)\u7ed3\u6784\u53162.receiver).set((Object)\u7ed3\u6784\u53163, object);
        return Unit.INSTANCE;
    }
}

