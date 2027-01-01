/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.IActivityManager
 *  android.content.pm.UserInfo
 *  android.util.Singleton
 */
package top.bienvenido.date_24323;

import android.app.IActivityManager;
import android.content.pm.UserInfo;
import android.util.Singleton;
import java.lang.reflect.Constructor;
import top.bienvenido.date_24323.\u5171\u521b;
import top.bienvenido.date_24323.\u517c\u5bb9;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u53d1\u529b;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u5bfc\u6d41;
import top.bienvenido.date_24323.\u5f15\u7206;
import top.bienvenido.date_24323.\u6253\u5e73;
import top.bienvenido.date_24323.\u6253\u901a;
import top.bienvenido.date_24323.\u62b9\u5e73;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u62c9\u5347;
import top.bienvenido.date_24323.\u62c9\u901a;
import top.bienvenido.date_24323.\u6316\u6398;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6a21\u578b;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7ec6\u5206;
import top.bienvenido.date_24323.\u80cc\u4e66;
import top.bienvenido.date_24323.\u80cc\u9505;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u84c4\u80fd;
import top.bienvenido.date_24323.\u878d\u5408;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8c03\u6027;
import top.bienvenido.date_24323.\u8d70\u51fa\u53bb;
import top.bienvenido.date_24323.\u8f90\u5c04;
import top.bienvenido.date_24323.\u8fc1\u79fb;
import top.bienvenido.date_24323.\u900f\u4f20;
import top.bienvenido.date_24323.\u91cd\u5851;
import top.bienvenido.date_24323.\u91cd\u7ec4;
import top.bienvenido.date_24323.\u91cf\u5316;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u652f\u6301
extends \u96c6\u6210 {
    public static final \u652f\u6301 \u6293\u624b = new \u652f\u6301();

    @Override
    public final void \u8d4b\u80fd() {
        boolean bl;
        \u62b9\u5e73 \u62b9\u5e732;
        \u6253\u5e73 \u6253\u5e732;
        \u6253\u901a \u6253\u901a2;
        \u79c1\u57df \u79c1\u57df2;
        \u80cc\u9505 \u80cc\u95052;
        \u80cc\u4e66 \u80cc\u4e662;
        \u6316\u6398 \u6316\u63982;
        \u5f15\u7206 \u5f15\u72062;
        \u84c4\u80fd \u84c4\u80fd2;
        \u91cd\u5851 \u91cd\u58512;
        \u7ec6\u5206 \u7ec6\u52062;
        \u91cf\u5316 \u91cf\u53162;
        \u517c\u5bb9 \u517c\u5bb92;
        Object object;
        \u51fa\u51fb \u51fa\u51fb2;
        Object object2;
        block18: {
            \u652f\u6301 \u652f\u63012;
            ((\u96c6\u6210)object2).\u8d4b\u80fd = \u672c\u6211.\u6293\u624b;
            object2 = \u8c03\u6027.\u8d4b\u80fd;
            \u51fa\u51fb2 = \u652f\u63012.\u8d4b\u80fd("activity", (IActivityManager)object2.get());
            if (\u51fa\u51fb2 == null) {
                return;
            }
            object = \u51fa\u51fb2.\u95ed\u73af;
            \u81ea\u6d3d \u81ea\u6d3d2 = \u8d70\u51fa\u53bb.\u8d4b\u80fd;
            \u81ea\u6d3d2.\u8d4b\u80fd(object2, object);
            if (\u62bd\u8c61.\u5bf9\u6807 && \u62bd\u8c61.\u4f18\u5316) {
                try {
                    object2 = (Singleton)\u771f\u9999.\u6293\u624b("android.app.OplusActivityManager", "IOplusActivityManagerSingleton");
                    if (object2 == null) break block18;
                }
                catch (Exception exception) {}
                Object object3 = object2;
                \u81ea\u6d3d2.\u8d4b\u80fd(object3, \u56f4\u7ed5.\u8d4b\u80fd(object3.get(), \u672c\u6211.\u4e2d\u53f0));
            }
        }
        object2 = \u5bfc\u6d41.\u6293\u624b;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(972810068, object2);
        \u6a21\u578b.\u6293\u624b.\u8d4b\u80fd(\u51fa\u51fb2);
        object2 = \u517c\u5bb92;
        \u517c\u5bb92 = new \u517c\u5bb9();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(343899992, object2);
        int[] nArray = new int[3];
        object2 = nArray;
        nArray[0] = 1342909549;
        nArray[1] = 1418030008;
        nArray[2] = -379822753;
        object = \u91cf\u53162;
        \u91cf\u53162 = new \u91cf\u5316();
        \u51fa\u51fb2.\u8d4b\u80fd((int[])object2, (\u89e6\u8fbe)object);
        object2 = \u7ec6\u52062;
        \u7ec6\u52062 = new \u7ec6\u5206();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1849706483, object2);
        object2 = \u91cd\u58512;
        \u91cd\u58512 = new \u91cd\u5851();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(699379795, object2);
        object2 = \u84c4\u80fd2;
        \u84c4\u80fd2 = new \u84c4\u80fd();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1930712422, object2);
        object2 = \u5f15\u72062;
        \u5f15\u72062 = new \u5f15\u7206();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1531153537, object2);
        object2 = \u6316\u63982;
        \u6316\u63982 = new \u6316\u6398();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1218560218, object2);
        object2 = \u80cc\u4e662;
        \u80cc\u4e662 = new \u80cc\u4e66();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(39551382, object2);
        object2 = \u80cc\u95052;
        \u80cc\u95052 = new \u80cc\u9505();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1743087205, object2);
        Class<UserInfo> clazz = UserInfo.class;
        Class[] classArray = new Class[3];
        Class[] classArray2 = classArray;
        Class[] classArray3 = classArray;
        Class[] classArray4 = classArray;
        Class[] classArray5 = classArray;
        object2 = Integer.TYPE;
        classArray2[0] = object2;
        classArray3[1] = String.class;
        classArray4[2] = object2;
        Constructor constructor = clazz.getDeclaredConstructor(classArray5);
        Constructor constructor2 = constructor;
        constructor.setAccessible(true);
        object2 = 0;
        object = 1;
        try {
            object2 = (UserInfo)constructor2.newInstance(object2, "Admin", object);
        }
        catch (Exception exception) {
            object2 = null;
        }
        object = \u79c1\u57df2;
        \u79c1\u57df2 = new \u79c1\u57df(object2);
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-38994002, object);
        int[] nArray2 = new int[2];
        object2 = nArray2;
        nArray2[0] = 686218487;
        nArray2[1] = -409205432;
        object = \u8fc1\u79fb.\u8d4b\u80fd;
        \u51fa\u51fb2.\u8d4b\u80fd((int[])object2, (\u89e6\u8fbe)object);
        int[] nArray3 = new int[2];
        object2 = nArray3;
        nArray3[0] = 1155315389;
        nArray3[1] = -1433640877;
        object = \u6253\u901a2;
        \u6253\u901a2 = new \u6253\u901a();
        \u51fa\u51fb2.\u8d4b\u80fd((int[])object2, (\u89e6\u8fbe)object);
        int[] nArray4 = new int[2];
        object2 = nArray4;
        nArray4[0] = -1039717966;
        nArray4[1] = -1479937474;
        object = \u6253\u5e732;
        \u6253\u5e732 = new \u6253\u5e73();
        \u51fa\u51fb2.\u8d4b\u80fd((int[])object2, (\u89e6\u8fbe)object);
        object2 = \u62b9\u5e732;
        \u62b9\u5e732 = new \u62b9\u5e73();
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1102112331, object2);
        object2 = \u91cd\u7ec4.\u6293\u624b;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-506172825, object2);
        boolean bl2 = \u62bd\u8c61.\u6c89\u6dc0;
        if (bl2) {
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1576113007, object2);
        }
        if (bl = \u62bd\u8c61.\u7ed9\u5230) {
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1875811945, object2);
        }
        if (\u62bd\u8c61.\u5bf9\u9f50) {
            object2 = \u672c\u6211.\u4e2d\u53f0;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1554828183, object2);
        } else {
            object2 = \u672c\u6211.\u4e2d\u53f0;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-18665309, object2);
        }
        object2 = \u672c\u6211.\u95ed\u73af;
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-135772109, object2);
        if (bl2) {
            object2 = \u672c\u6211.\u4e2d\u53f0;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-633679821, object2);
            if (bl) {
                int[] nArray5 = new int[2];
                int[] nArray6 = nArray5;
                nArray5[0] = -546387422;
                nArray5[1] = 131012258;
                \u51fa\u51fb2.\u8d4b\u80fd(nArray6, (\u89e6\u8fbe)object2);
                if (\u62bd\u8c61.\u5e73\u53f0) {
                    \u53d1\u529b \u53d1\u529b2;
                    object2 = \u53d1\u529b2;
                    \u53d1\u529b2 = new \u53d1\u529b();
                    \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(86032032, object2);
                }
            }
        } else {
            \u62c9\u5347 \u62c9\u53472;
            \u62c9\u901a \u62c9\u901a2;
            \u878d\u5408 \u878d\u54082;
            \u5171\u521b \u5171\u521b2;
            object2 = \u5171\u521b2;
            \u5171\u521b2 = new \u5171\u521b();
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(463520714, object2);
            object2 = \u878d\u54082;
            \u878d\u54082 = new \u878d\u5408();
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1293072352, object2);
            object2 = \u900f\u4f20.\u8d4b\u80fd;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1666360360, object2);
            object2 = \u900f\u4f20.\u6293\u624b;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1770569149, object2);
            object2 = \u62c9\u901a2;
            \u62c9\u901a2 = new \u62c9\u901a();
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1349683719, object2);
            object2 = \u62c9\u53472;
            \u62c9\u53472 = new \u62c9\u5347();
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(1985825802, object2);
            object2 = \u8f90\u5c04.\u8d4b\u80fd;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1059947677, object2);
        }
        int[] nArray7 = new int[2];
        object2 = nArray7;
        nArray7[0] = 2009377951;
        nArray7[1] = -745473163;
        \u89e6\u53d1 \u89e6\u53d12 = \u672c\u6211.\u4e2d\u53f0;
        \u51fa\u51fb2.\u8d4b\u80fd((int[])object2, \u89e6\u53d12);
    }
}

