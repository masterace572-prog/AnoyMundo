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

public final class \u7b56\u7565
extends FunctionReferenceImpl
implements Function4 {
    public static final \u7b56\u7565 \u8d4b\u80fd = new \u7b56\u7565();

    public \u7b56\u7565() {
        super(4, \u94f8\u9020.class, "queryIntentActivities", "queryIntentActivities(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;", 0);
    }

    public final Object invoke(Object object, Object object2, Object object3, Object object4) {
        \u94f8\u9020 \u94f8\u90202 = (\u94f8\u9020)object;
        \u7b56\u7565 \u7b56\u75652 = (Intent)object2;
        object = (String)object3;
        return \u94f8\u90202.\u4e2d\u53f0((Intent)\u7b56\u75652, (String)object, ((Number)object4).intValue());
    }
}

