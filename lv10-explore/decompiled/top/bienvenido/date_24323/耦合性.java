/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.view.WindowManager$LayoutParams
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.view.WindowManager;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import top.bienvenido.date_24323.\u4fbf\u6377\u6027;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5e73\u53f0\u5316;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7a33\u5b9a\u6027;
import top.bienvenido.date_24323.\u7eb5\u5411;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u8026\u5408\u6027
extends \u96c6\u6210 {
    public static final \u8026\u5408\u6027 \u6293\u624b = new \u8026\u5408\u6027();

    public static final Unit \u8d4b\u80fd(\u5e73\u53f0\u5316 \u5e73\u53f0\u53162, WindowManager.LayoutParams layoutParams, String string) {
        layoutParams.packageName = string;
        int n = layoutParams.type;
        if (\u753b\u997c.\u8d4b\u80fd(\u5e73\u53f0\u53162.\u8d4b\u80fd, \u5e73\u53f0\u53162.\u6293\u624b, n) >= 0) {
            layoutParams.type = 2038;
        }
        return Unit.INSTANCE;
    }

    @Override
    public final void \u8d4b\u80fd() {
        Object object;
        Object object2 = \u672c\u6211.\u4e2d\u53f0;
        ((\u96c6\u6210)object6).\u8d4b\u80fd = object2;
        Class<?> clazz = Class.forName("android.view.WindowManagerGlobal");
        Class<WindowManager.LayoutParams> clazz2 = \u771f\u9999.\u6293\u624b(clazz, "getWindowSession").\u8d4b\u80fd((Object)null, new Object[0]);
        if (clazz2 != null) {
            \u7eb5\u5411 \u7eb5\u54112;
            Object object3;
            \u51fa\u51fb \u51fa\u51fb2;
            object = \u51fa\u51fb2;
            \u771f\u9999.\u8d4b\u80fd(clazz, "sWindowSession", new \u51fa\u51fb((Object)clazz2, (\u89e6\u8fbe)object2).\u95ed\u73af);
            int[] nArray = new int[7];
            object2 = nArray;
            nArray[0] = 96417;
            nArray[1] = -52475205;
            nArray[2] = -920924064;
            nArray[3] = -554281187;
            nArray[4] = -1246845601;
            nArray[5] = -129352154;
            nArray[6] = 716732643;
            clazz2 = WindowManager.LayoutParams.class;
            if (\u62bd\u8c61.\u843d\u5730) {
                new \u5e73\u53f0\u5316(0).\u6293\u624b = 5;
                int[] nArray2 = new int[5];
                object3 = nArray2;
                nArray2[0] = 2002;
                nArray2[1] = 2003;
                nArray2[2] = 2006;
                nArray2[3] = 2007;
                nArray2[4] = 2010;
                new \u5e73\u53f0\u5316(0).\u8d4b\u80fd = (int[])object3;
                object3 = (arg_0, arg_1) -> \u8026\u5408\u6027.\u8d4b\u80fd(new \u5e73\u53f0\u5316(0), arg_0, arg_1);
            } else {
                \u7a33\u5b9a\u6027 \u7a33\u5b9a\u60272;
                object3 = \u7a33\u5b9a\u60272;
                \u7a33\u5b9a\u60272 = new \u7a33\u5b9a\u6027((Object)\u4fbf\u6377\u6027.\u8d4b\u80fd);
            }
            Object object4 = object;
            object = \u7eb5\u54112;
            \u7eb5\u54112 = new \u7eb5\u5411(clazz2, (Function2)object3);
            ((\u51fa\u51fb)object4).\u8d4b\u80fd((int[])object2, (\u89e6\u8fbe)object);
            object2 = ((\u51fa\u51fb)object4).\u95ed\u73af;
        } else {
            object2 = null;
        }
        clazz2 = "window";
        object = \u771f\u9999.\u6293\u624b(clazz, "getWindowManagerService").\u8d4b\u80fd((Object)null, new Object[0]);
        if (object != null && (object6 = ((\u96c6\u6210)object6).\u8d4b\u80fd((String)((Object)clazz2), object)) != null) {
            \u771f\u9999.\u8d4b\u80fd(clazz, "sWindowManagerService", ((\u51fa\u51fb)object6).\u95ed\u73af);
            clazz = "com.android.internal.policy.";
            if (!\u62bd\u8c61.\u6293\u624b) {
                clazz = (String)((Object)clazz) + "impl.";
            }
            \u771f\u9999.\u8d4b\u80fd(clazz + "PhoneWindow$WindowManagerHolder", "sWindowManager").\u8d4b\u80fd((Object)null, ((\u51fa\u51fb)object6).\u95ed\u73af);
            if (object2 != null) {
                \u79c1\u57df \u79c1\u57df2;
                Object object5 = object6;
                Object object6 = \u79c1\u57df2;
                \u79c1\u57df2 = new \u79c1\u57df(object2);
                ((\u51fa\u51fb)object5).\u8d4b\u80fd.\u8d4b\u80fd(1788161260, object6);
                return;
            }
        }
    }
}

