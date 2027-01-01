/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.FunctionReferenceImpl
 */
package top.bienvenido.date_24323;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import top.bienvenido.date_24323.\u6253\u78e8;

public final class \u7ed9\u5230
extends FunctionReferenceImpl
implements Function1 {
    public \u7ed9\u5230() {
        super(1, null, \u6253\u78e8.class, "returnThisFunction", "returnThisFunction(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;", 1);
    }

    public final Object invoke(Object object) {
        Object[] cfr_ignored_0 = (Object[])object;
        return (String)this.receiver;
    }
}

