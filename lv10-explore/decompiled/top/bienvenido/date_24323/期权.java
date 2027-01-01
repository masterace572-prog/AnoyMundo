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

public final class \u671f\u6743
extends FunctionReferenceImpl
implements Function4 {
    public static final \u671f\u6743 \u8d4b\u80fd = new \u671f\u6743();

    public \u671f\u6743() {
        super(4, \u6d41\u5931.class, "queryIntentServices", "queryIntentServices(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;", 0);
    }

    public final Object invoke(Object object, Object object2, Object object3, Object object4) {
        \u6d41\u5931 \u6d41\u59312 = (\u6d41\u5931)object;
        \u671f\u6743 \u671f\u67432 = (Intent)object2;
        object = (String)object3;
        return \u6d41\u59312.\u6293\u624b((Intent)\u671f\u67432, (String)object, ((Number)object4).intValue());
    }
}

