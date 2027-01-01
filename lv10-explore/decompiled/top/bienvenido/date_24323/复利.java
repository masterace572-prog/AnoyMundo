/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  kotlin.jvm.functions.Function4
 *  kotlin.jvm.internal.FunctionReferenceImpl
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u590d\u5229
extends FunctionReferenceImpl
implements Function4 {
    public static final \u590d\u5229 \u8d4b\u80fd = new \u590d\u5229();

    public \u590d\u5229() {
        super(4, \u94f8\u9020.class, "resolveIntent", "resolveIntent(Landroid/content/Intent;Ljava/lang/String;I)Landroid/content/pm/ResolveInfo;", 0);
    }

    public final Object invoke(Object object, Object object2, Object object3, Object object4) {
        \u94f8\u9020 \u94f8\u90202 = (\u94f8\u9020)object;
        \u590d\u5229 \u590d\u52292 = (Intent)object2;
        object = (String)object3;
        return \u94f8\u90202.\u843d\u5730((Intent)\u590d\u52292, (String)object, ((Number)object4).intValue());
    }
}

