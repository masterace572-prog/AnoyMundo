/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.util.Singleton
 */
package top.bienvenido.date_24323;

import android.util.Singleton;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8d70\u51fa\u53bb;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u9080\u8bf7
extends \u96c6\u6210 {
    public static final \u9080\u8bf7 \u6293\u624b = new \u9080\u8bf7();

    @Override
    public final void \u8d4b\u80fd() {
        Object object;
        \u9080\u8bf7 \u9080\u8bf72 = (Singleton)\u771f\u9999.\u6293\u624b("com.hihonor.android.content.pm.HwPackageManager", "PACKAGE_MANAGER_SINGLETON");
        if (\u9080\u8bf72 == null || (object = \u9080\u8bf72.get()) == null) {
            return;
        }
        object = \u56f4\u7ed5.\u8d4b\u80fd(object, \u672c\u6211.\u4e2d\u53f0);
        \u8d70\u51fa\u53bb.\u8d4b\u80fd.\u8d4b\u80fd((Object)\u9080\u8bf72, object);
    }
}

