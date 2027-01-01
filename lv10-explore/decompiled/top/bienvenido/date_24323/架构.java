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
import top.bienvenido.date_24323.\u6d41\u5931;

public final class \u67b6\u6784
extends FunctionReferenceImpl
implements Function4 {
    public static final \u67b6\u6784 \u8d4b\u80fd = new \u67b6\u6784();

    public \u67b6\u6784() {
        super(4, \u6d41\u5931.class, "queryIntentActivities", "queryIntentActivities(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;", 0);
    }

    public final Object invoke(Object object, Object object2, Object object3, Object object4) {
        \u6d41\u5931 \u6d41\u59312 = (\u6d41\u5931)object;
        \u67b6\u6784 \u67b6\u67842 = (Intent)object2;
        object = (String)object3;
        return \u6d41\u59312.\u4e2d\u53f0((Intent)\u67b6\u67842, (String)object, ((Number)object4).intValue());
    }
}

