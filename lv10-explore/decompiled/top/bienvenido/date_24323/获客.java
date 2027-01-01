/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import top.bienvenido.date_24323.\u4f18\u5148\u7ea7;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u56f0\u5c40;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public abstract class \u83b7\u5ba2 {
    public static final Object \u8d4b\u80fd(int n, \u89e6\u8fbe \u89e6\u8fbe2, Object object) {
        \u51fa\u51fb \u51fa\u51fb2 = new \u51fa\u51fb(object, \u672c\u6211.\u8d4b\u80fd);
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(n, \u89e6\u8fbe2);
        return \u51fa\u51fb2.\u95ed\u73af;
    }

    public static \u56f0\u5c40 \u8d4b\u80fd(int n, \u89e6\u8fbe \u89e6\u8fbe2) {
        return new \u56f0\u5c40(arg_0 -> \u83b7\u5ba2.\u8d4b\u80fd(n, \u89e6\u8fbe2, arg_0));
    }

    public static boolean \u8d4b\u80fd(Class object, String object2) {
        if ((object2 = ((\u81ea\u6d3d)(object = \u771f\u9999.\u8d4b\u80fd((Class)object, (String)object2))).\u8d4b\u80fd(null)) != null) {
            Object object3 = object;
            \u51fa\u51fb \u51fa\u51fb2 = new \u51fa\u51fb(object2, \u672c\u6211.\u8d4b\u80fd);
            object = \u83b7\u5ba2.\u8d4b\u80fd(-1850562866, \u4f18\u5148\u7ea7.\u6293\u624b);
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-89840621, object);
            object = \u83b7\u5ba2.\u8d4b\u80fd(774213295, \u672c\u6211.\u6c89\u6dc0);
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1315692475, object);
            ((\u81ea\u6d3d)object3).\u8d4b\u80fd((Object)null, \u51fa\u51fb2.\u95ed\u73af);
            return true;
        }
        return false;
    }
}

