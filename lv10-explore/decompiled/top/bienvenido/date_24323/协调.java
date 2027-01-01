/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u5171\u521b;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u56f0\u5c40;
import top.bienvenido.date_24323.\u5f15\u5bfc;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u62c9\u5347;
import top.bienvenido.date_24323.\u62c9\u901a;
import top.bienvenido.date_24323.\u652f\u6491;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6a21\u578b;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u878d\u5408;
import top.bienvenido.date_24323.\u8d70\u51fa\u53bb;
import top.bienvenido.date_24323.\u8f90\u5c04;
import top.bienvenido.date_24323.\u900f\u4f20;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u534f\u8c03
extends \u96c6\u6210 {
    public static final \u534f\u8c03 \u6293\u624b = new \u534f\u8c03();

    @Override
    public final void \u8d4b\u80fd() {
        \u56f0\u5c40 \u56f0\u5c402;
        Object object;
        Object object2;
        block9: {
            block8: {
                ((\u96c6\u6210)object).\u8d4b\u80fd = \u672c\u6211.\u4e2d\u53f0;
                object2 = \u771f\u9999.\u6293\u624b("android.app.ActivityTaskManager", "IActivityTaskManagerSingleton");
                if (object2 == null) break block8;
                object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("activity_task", ((\u96c6\u6210)object).\u8d4b\u80fd, null);
                if (object != null) break block9;
            }
            return;
        }
        Class[] classArray = ((\u51fa\u51fb)object).\u95ed\u73af;
        \u8d70\u51fa\u53bb.\u8d4b\u80fd.\u8d4b\u80fd(object2, (Object)classArray);
        if (\u62bd\u8c61.\u5347\u7ea7) {
            object2 = "getService";
            classArray = \u4e0b\u6c89.\u6293\u624b;
            try {
                object2 = \u771f\u9999.\u8d4b\u80fd(Class.forName(\u62bd\u8c61.\u8ddf\u8fdb && \u62bd\u8c61.\u5e73\u53f0 ? "com.hihonor.android.app.HwActivityTaskManager" : "com.huawei.android.app.HwActivityTaskManager"), (String)object2, classArray);
            }
            catch (Exception exception) {
                object2 = \u81ea\u6d3d.\u8d4b\u80fd;
            }
            ((\u81ea\u6d3d)object2).\u8d4b\u80fd((Object)null, new Object[0]);
        }
        \u6a21\u578b.\u6293\u624b.\u8d4b\u80fd((\u51fa\u51fb)object);
        if (!\u62bd\u8c61.\u5e73\u53f0) {
            \u62c9\u5347 \u62c9\u53472;
            \u62c9\u901a \u62c9\u901a2;
            \u878d\u5408 \u878d\u54082;
            \u5171\u521b \u5171\u521b2;
            Object object3 = object;
            object2 = \u5171\u521b2;
            \u5171\u521b2 = new \u5171\u521b();
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(463520714, object2);
            object2 = \u878d\u54082;
            \u878d\u54082 = new \u878d\u5408();
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(1293072352, object2);
            object2 = \u900f\u4f20.\u8d4b\u80fd;
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(-1666360360, object2);
            object2 = \u900f\u4f20.\u6293\u624b;
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(1770569149, object2);
            object2 = \u62c9\u901a2;
            \u62c9\u901a2 = new \u62c9\u901a();
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(1349683719, object2);
            object2 = \u62c9\u53472;
            \u62c9\u53472 = new \u62c9\u5347();
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(1985825802, object2);
            object2 = \u5f15\u5bfc.\u8d4b\u80fd;
            ((\u51fa\u51fb)object3).\u8d4b\u80fd.\u8d4b\u80fd(-1111243300, object2);
        }
        Object object4 = object;
        object = \u56f0\u5c402;
        \u56f0\u5c402 = new \u56f0\u5c40(new \u652f\u6491());
        ((\u51fa\u51fb)object4).\u8d4b\u80fd.\u8d4b\u80fd(-516686740, object);
        object = \u8f90\u5c04.\u8d4b\u80fd;
        ((\u51fa\u51fb)object4).\u8d4b\u80fd.\u8d4b\u80fd(-1059947677, object);
    }
}

