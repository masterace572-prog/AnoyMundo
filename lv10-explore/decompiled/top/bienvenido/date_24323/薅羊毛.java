/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.android.internal.infra.AndroidFuture
 */
package top.bienvenido.date_24323;

import com.android.internal.infra.AndroidFuture;
import top.bienvenido.date_24323.\u501f\u4e1c\u98ce;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u62c9\u65b0;
import top.bienvenido.date_24323.\u65ad\u820d\u79bb;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u79c0\u808c\u8089;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u8585\u7f8a\u6bdb
extends \u96c6\u6210 {
    public static final \u8585\u7f8a\u6bdb \u6293\u624b = new \u8585\u7f8a\u6bdb();

    @Override
    public final void \u8d4b\u80fd() {
        \u89e6\u53d1 \u89e6\u53d12;
        boolean bl = \u62bd\u8c61.\u5e73\u53f0;
        if (bl && !\u62bd\u8c61.\u54cd\u5e94) {
            \u79c0\u808c\u8089 \u79c0\u808c\u80892;
            \u89e6\u53d12 = \u79c0\u808c\u80892;
            \u79c0\u808c\u80892 = new \u79c0\u808c\u8089();
        } else {
            \u89e6\u53d12 = \u672c\u6211.\u4e2d\u53f0;
        }
        ((\u96c6\u6210)object).\u8d4b\u80fd = \u89e6\u53d12;
        Object object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("shortcut", \u89e6\u53d12, null);
        if (object != null) {
            if (\u62bd\u8c61.\u54cd\u5e94) {
                \u65ad\u820d\u79bb \u65ad\u820d\u79bb2;
                \u501f\u4e1c\u98ce \u501f\u4e1c\u98ce2;
                Object object2 = object;
                object = \u501f\u4e1c\u98ce2;
                \u501f\u4e1c\u98ce2 = new \u501f\u4e1c\u98ce();
                ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(451961580, object);
                object = \u65ad\u820d\u79bb2;
                \u65ad\u820d\u79bb2 = new \u65ad\u820d\u79bb();
                ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(532289435, object);
                ((\u51fa\u51fb)object2).\u8d4b\u80fd(new int[]{-822057436, 501628912, -658792913}, \u672c\u6211.\u6c89\u6dc0);
                object = \u62c9\u65b0.\u8d4b\u80fd;
                ((\u51fa\u51fb)object2).\u8d4b\u80fd(new int[]{-2037178825, -329985383}, new \u79c1\u57df(object));
                return;
            }
            if (bl) {
                \u79c1\u57df \u79c1\u57df2;
                \u79c1\u57df \u79c1\u57df3;
                Object object3 = object;
                object = AndroidFuture.completedFuture((Object)\u62c9\u65b0.\u8d4b\u80fd);
                \u79c1\u57df \u79c1\u57df4 = \u79c1\u57df3;
                \u79c1\u57df3 = new \u79c1\u57df(object);
                ((\u51fa\u51fb)object3).\u8d4b\u80fd(new int[]{-329985383, -2037178825}, \u79c1\u57df4);
                object = AndroidFuture.completedFuture((Object)Boolean.FALSE);
                \u79c1\u57df4 = \u79c1\u57df2;
                \u79c1\u57df2 = new \u79c1\u57df(object);
                ((\u51fa\u51fb)object3).\u8d4b\u80fd(new int[]{-658792913, 501628912, 451961580, -822057436}, \u79c1\u57df4);
                return;
            }
        }
    }
}

