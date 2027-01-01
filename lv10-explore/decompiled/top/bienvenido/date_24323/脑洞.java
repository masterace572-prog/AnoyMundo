/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.TypeIntrinsics
 */
package top.bienvenido.date_24323;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.TypeIntrinsics;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8111\u66b4;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public final class \u8111\u6d1e {
    public final \u81ea\u6d3d \u8d4b\u80fd = \u771f\u9999.\u8d4b\u80fd("android.app.PropertyInvalidatedCache", "mCache");
    public final Function1 \u6293\u624b;

    public \u8111\u6d1e() {
        Function1 function1;
        if (\u62bd\u8c61.\u5bf9\u6807) {
            \u8111\u66b4 \u8111\u66b42;
            function1 = \u8111\u66b42;
            \u8111\u66b42 = new \u8111\u66b4();
        } else {
            function1 = \u8111\u6d1e::\u8d4b\u80fd;
        }
        this.\u6293\u624b = function1;
    }

    public static final Unit \u8d4b\u80fd(Object object) {
        TypeIntrinsics.asMutableMap((Object)object).clear();
        return Unit.INSTANCE;
    }

    public final void \u8d4b\u80fd(Class object, String object2) {
        Class clazz = object;
        \u8111\u6d1e \u8111\u6d1e2 = \u8111\u6d1e3;
        \u8111\u6d1e \u8111\u6d1e3 = \u8111\u6d1e2.\u6293\u624b;
        object = \u8111\u6d1e2.\u8d4b\u80fd;
        if ((object2 = \u771f\u9999.\u4e2d\u53f0(clazz, (String)object2)) == null) {
            return;
        }
        \u8111\u6d1e3.invoke(((\u81ea\u6d3d)object).\u8d4b\u80fd(object2));
    }
}

