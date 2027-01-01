/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.view.WindowManager$LayoutParams
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.FunctionReferenceImpl
 *  kotlin.reflect.KMutableProperty1
 */
package top.bienvenido.date_24323;

import android.view.WindowManager;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KMutableProperty1;

public final class \u7a33\u5b9a\u6027
extends FunctionReferenceImpl
implements Function2 {
    public \u7a33\u5b9a\u6027(Object object) {
        super(2, object, KMutableProperty1.class, "set", "set(Ljava/lang/Object;Ljava/lang/Object;)V", 0);
    }

    public final Object invoke(Object object, Object object2) {
        \u7a33\u5b9a\u6027 \u7a33\u5b9a\u60272 = \u7a33\u5b9a\u60273;
        \u7a33\u5b9a\u6027 \u7a33\u5b9a\u60273 = (WindowManager.LayoutParams)object;
        object = (String)object2;
        ((KMutableProperty1)\u7a33\u5b9a\u60272.receiver).set((Object)\u7a33\u5b9a\u60273, object);
        return Unit.INSTANCE;
    }
}

