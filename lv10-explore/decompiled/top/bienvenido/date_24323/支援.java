/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.servertransaction.LaunchActivityItem
 *  android.os.IBinder
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.Ref$ObjectRef
 */
package top.bienvenido.date_24323;

import android.app.servertransaction.LaunchActivityItem;
import android.os.IBinder;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref;
import top.bienvenido.date_24323.\u5171\u521b;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5f15\u5bfc;
import top.bienvenido.date_24323.\u611f\u77e5;
import top.bienvenido.date_24323.\u62c9\u5347;
import top.bienvenido.date_24323.\u62c9\u901a;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u878d\u5408;
import top.bienvenido.date_24323.\u900f\u4f20;

public final class \u652f\u63f4
implements Function2 {
    public final \u81ea\u6d3d \u8d4b\u80fd = \u771f\u9999.\u8d4b\u80fd(LaunchActivityItem.class, "mActivityClientController");
    public final /* synthetic */ Ref.ObjectRef \u6293\u624b;
    public final /* synthetic */ \u611f\u77e5 \u4e2d\u53f0;

    public \u652f\u63f4(Ref.ObjectRef objectRef, \u611f\u77e5 \u611f\u77e52) {
        this.\u6293\u624b = objectRef;
        this.\u4e2d\u53f0 = \u611f\u77e52;
    }

    public final Object invoke(Object object, Object object2) {
        \u62c9\u5347 \u62c9\u53472;
        \u62c9\u901a \u62c9\u901a2;
        \u878d\u5408 \u878d\u54082;
        \u5171\u521b \u5171\u521b2;
        \u652f\u63f4 \u652f\u63f42 = object3;
        Object object3 = (IBinder)object2;
        object2 = \u652f\u63f42.\u6293\u624b;
        ((Ref.ObjectRef)object2).element = \u652f\u63f42.\u4e2d\u53f0;
        ((\u611f\u77e5)((Ref.ObjectRef)object2).element).\u8d4b\u80fd(object, (IBinder)object3);
        object3 = Unit.INSTANCE;
        object2 = \u652f\u63f42.\u8d4b\u80fd;
        Object object4 = ((\u81ea\u6d3d)object2).\u8d4b\u80fd(object);
        if (object4 == null) {
            return object3;
        }
        \u652f\u63f4 \u652f\u63f43 = object3;
        \u51fa\u51fb \u51fa\u51fb2 = new \u51fa\u51fb(object4, \u672c\u6211.\u6293\u624b);
        object3 = \u5171\u521b2;
        \u5171\u521b2 = new \u5171\u521b();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(463520714, object3);
        object3 = \u878d\u54082;
        \u878d\u54082 = new \u878d\u5408();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1293072352, object3);
        object3 = \u900f\u4f20.\u8d4b\u80fd;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1666360360, object3);
        object3 = \u900f\u4f20.\u6293\u624b;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1770569149, object3);
        object3 = \u62c9\u901a2;
        \u62c9\u901a2 = new \u62c9\u901a();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1349683719, object3);
        object3 = \u62c9\u53472;
        \u62c9\u53472 = new \u62c9\u5347();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1985825802, object3);
        object3 = \u5f15\u5bfc.\u8d4b\u80fd;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1111243300, object3);
        ((\u81ea\u6d3d)object2).\u8d4b\u80fd(object, \u51fa\u51fb2.\u95ed\u73af);
        return \u652f\u63f43;
    }
}

