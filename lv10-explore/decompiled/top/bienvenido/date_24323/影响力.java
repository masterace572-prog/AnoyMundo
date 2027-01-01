/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.UserInfo
 *  android.os.PersistableBundle
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.content.pm.UserInfo;
import android.os.PersistableBundle;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u5f71\u54cd\u529b
extends \u96c6\u6210 {
    public static final \u5f71\u54cd\u529b \u6293\u624b = new \u5f71\u54cd\u529b();

    @Override
    public final void \u8d4b\u80fd() {
        \u5f71\u54cd\u529b \u5f71\u54cd\u529b2 = object;
        Object object = \u672c\u6211.\u4e2d\u53f0;
        \u5f71\u54cd\u529b2.\u8d4b\u80fd = object;
        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("user", (\u89e6\u8fbe)object, null)) != null) {
            \u79c1\u57df \u79c1\u57df2;
            \u79c1\u57df \u79c1\u57df3;
            \u79c1\u57df \u79c1\u57df4;
            \u79c1\u57df \u79c1\u57df5 = \u79c1\u57df4;
            \u79c1\u57df4 = new \u79c1\u57df("user");
            ((\u51fa\u51fb)object).\u8d4b\u80fd.\u8d4b\u80fd(1811233388, \u79c1\u57df5);
            if (\u62bd\u8c61.\u7ed9\u5230) {
                UserInfo userInfo;
                \u79c1\u57df5 = userInfo;
                userInfo = new UserInfo(0, "user", null, 16387, "android.os.usertype.profile.MANAGED");
            } else {
                UserInfo userInfo;
                \u79c1\u57df5 = userInfo;
                userInfo = new UserInfo(0, "user", null, 16387);
            }
            Object object2 = object;
            Object object3 = CollectionsKt.arrayListOf((Object[])new UserInfo[]{\u79c1\u57df5});
            \u79c1\u57df \u79c1\u57df6 = \u79c1\u57df3;
            \u79c1\u57df3 = new \u79c1\u57df(object3);
            ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(1967404114, \u79c1\u57df6);
            object3 = \u79c1\u57df2;
            \u79c1\u57df2 = new \u79c1\u57df(\u79c1\u57df5);
            ((\u51fa\u51fb)object2).\u8d4b\u80fd(new int[]{2016450557, 1811096719}, (\u89e6\u8fbe)object3);
            \u79c1\u57df5 = \u672c\u6211.\u95ed\u73af;
            ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(223144277, \u79c1\u57df5);
            if (\u62bd\u8c61.\u4e2d\u53f0) {
                \u79c1\u57df \u79c1\u57df7;
                Object object4 = object;
                object = PersistableBundle.EMPTY;
                \u79c1\u57df5 = \u79c1\u57df7;
                \u79c1\u57df7 = new \u79c1\u57df(object);
                ((\u51fa\u51fb)object4).\u8d4b\u80fd.\u8d4b\u80fd(-255616392, \u79c1\u57df5);
                return;
            }
        }
    }
}

