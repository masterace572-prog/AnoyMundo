/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageInfo
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.FunctionReferenceImpl
 */
package top.bienvenido.date_24323;

import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import top.bienvenido.date_24323.\u6269\u5c55;

public final class \u7c98\u6027
extends FunctionReferenceImpl
implements Function1 {
    public \u7c98\u6027() {
        super(1, (Object)\u6269\u5c55.\u8d4b\u80fd, \u6269\u5c55.class, "modifyPackageInfo", "modifyPackageInfo(Landroid/content/pm/PackageInfo;)V", 0);
    }

    public final Object invoke(Object object) {
        object = (PackageInfo)object;
        ((\u6269\u5c55)\u7c98\u60272.receiver).getClass();
        \u7c98\u6027 \u7c98\u60272 = ((PackageInfo)object).applicationInfo;
        if (\u7c98\u60272 != null && \u6269\u5c55.\u8d4b\u80fd((ApplicationInfo)\u7c98\u60272)) {
            Object object2 = object;
            \u6269\u5c55.\u8d4b\u80fd((ComponentInfo[])((PackageInfo)object2).activities, (ApplicationInfo)\u7c98\u60272);
            \u6269\u5c55.\u8d4b\u80fd((ComponentInfo[])((PackageInfo)object2).receivers, (ApplicationInfo)\u7c98\u60272);
            \u6269\u5c55.\u8d4b\u80fd((ComponentInfo[])((PackageInfo)object2).services, (ApplicationInfo)\u7c98\u60272);
            \u6269\u5c55.\u8d4b\u80fd((ComponentInfo[])((PackageInfo)object2).providers, (ApplicationInfo)\u7c98\u60272);
        }
        return Unit.INSTANCE;
    }
}

