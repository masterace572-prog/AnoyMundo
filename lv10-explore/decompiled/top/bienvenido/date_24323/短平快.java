/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.res.ObbInfo
 *  android.os.storage.StorageManager
 */
package top.bienvenido.date_24323;

import android.content.res.ObbInfo;
import android.os.storage.StorageManager;
import top.bienvenido.date_24323.\u4f18\u5148\u7ea7;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7cbe\u7ec6\u5316;
import top.bienvenido.date_24323.\u7eb5\u5411;
import top.bienvenido.date_24323.\u7ed3\u6784\u5316;
import top.bienvenido.date_24323.\u83b7\u5ba2;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u77ed\u5e73\u5feb
extends \u96c6\u6210 {
    public static final \u77ed\u5e73\u5feb \u6293\u624b = new \u77ed\u5e73\u5feb();

    @Override
    public final void \u8d4b\u80fd() {
        \u77ed\u5e73\u5feb \u77ed\u5e73\u5feb2 = clazz;
        Class<?> clazz = \u672c\u6211.\u4e2d\u53f0;
        \u77ed\u5e73\u5feb2.\u8d4b\u80fd = clazz;
        Object object = "mount";
        boolean bl = \u62bd\u8c61.\u843d\u5730;
        String string = bl ? null : "android.os.storage.IMountService$Stub";
        if ((clazz = \u6d1e\u81ea\u8eab.\u8d4b\u80fd((String)object, (\u89e6\u8fbe)((Object)clazz), string)) != null) {
            \u7eb5\u5411 \u7eb5\u54112;
            if (bl) {
                \u771f\u9999.\u8d4b\u80fd(StorageManager.class, "sStorageManager", null);
            } else {
                \u79c1\u57df \u79c1\u57df2;
                if (\u62bd\u8c61.\u4e2d\u53f0) {
                    \u771f\u9999.\u8d4b\u80fd(StorageManager.class, "sMountService", null);
                }
                object = \u79c1\u57df2;
                \u79c1\u57df2 = new \u79c1\u57df("mounted");
                ((\u51fa\u51fb)((Object)clazz)).\u8d4b\u80fd.\u8d4b\u80fd(-1526098847, object);
            }
            Class<?> clazz2 = clazz;
            clazz = \u7eb5\u54112;
            \u7eb5\u54112 = new \u7eb5\u5411(ObbInfo.class, new \u7ed3\u6784\u5316((Object)\u7cbe\u7ec6\u5316.\u8d4b\u80fd));
            ((\u51fa\u51fb)((Object)clazz2)).\u8d4b\u80fd.\u8d4b\u80fd(-123808234, clazz);
            clazz = \u4f18\u5148\u7ea7.\u6293\u624b;
            ((\u51fa\u51fb)((Object)clazz2)).\u8d4b\u80fd.\u8d4b\u80fd(-1850562866, clazz);
            if (\u62bd\u8c61.\u5347\u7ea7 && !\u83b7\u5ba2.\u8d4b\u80fd(clazz = Class.forName("android.common.HwFrameworkFactory"), "sFactory")) {
                \u83b7\u5ba2.\u8d4b\u80fd(clazz, "obj");
                return;
            }
        }
    }
}

