/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.util.LruCache
 *  android.util.Pair
 */
package top.bienvenido.date_24323;

import android.util.LruCache;
import android.util.Pair;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u611f\u77e5\u5ea6;
import top.bienvenido.date_24323.\u7ec4\u5408\u62f3;
import top.bienvenido.date_24323.\u9897\u7c92\u5ea6;

public final class \u65b9\u6cd5\u8bba
extends LruCache {
    public final \u515c\u5e95 \u8d4b\u80fd;
    public final \u515c\u5e95 \u6293\u624b;

    public \u65b9\u6cd5\u8bba() {
        super(64000);
        \u515c\u5e95 \u515c\u5e952;
        \u515c\u5e95 \u515c\u5e953;
        Object object = \u515c\u5e953;
        \u515c\u5e953 = new \u515c\u5e95(0);
        v1.\u8d4b\u80fd = object;
        object = \u515c\u5e952;
        \u515c\u5e952 = new \u515c\u5e95(0);
        v1.\u6293\u624b = object;
    }

    public final void \u8d4b\u80fd(\u611f\u77e5\u5ea6 \u611f\u77e5\u5ea62, \u7ec4\u5408\u62f3 \u7ec4\u5408\u62f32) {
        Pair pair;
        Object object = pair;
        Object object2 = \u611f\u77e5\u5ea62.\u8d4b\u80fd.type;
        pair = new Pair(object2, (Object)\u7ec4\u5408\u62f32.\u8d4b\u80fd);
        object2 = (\u9897\u7c92\u5ea6)this.\u8d4b\u80fd.get(object);
        if (object2 == null) {
            \u9897\u7c92\u5ea6 \u9897\u7c92\u5ea62;
            object2 = \u9897\u7c92\u5ea62;
            \u9897\u7c92\u5ea62 = new \u9897\u7c92\u5ea6(this);
        }
        \u65b9\u6cd5\u8bba \u65b9\u6cd5\u8bba2 = this;
        ((\u9897\u7c92\u5ea6)object2).\u8d4b\u80fd.add(\u611f\u77e5\u5ea62);
        \u65b9\u6cd5\u8bba2.\u8d4b\u80fd.put(object, object2);
        object = (\u9897\u7c92\u5ea6)\u65b9\u6cd5\u8bba2.\u6293\u624b.get(\u611f\u77e5\u5ea62.\u8d4b\u80fd);
        if (object == null) {
            \u9897\u7c92\u5ea6 \u9897\u7c92\u5ea63;
            object = \u9897\u7c92\u5ea63;
            \u9897\u7c92\u5ea63 = new \u9897\u7c92\u5ea6(this);
        }
        object.\u8d4b\u80fd.add(\u611f\u77e5\u5ea62);
        this.\u6293\u624b.put(\u611f\u77e5\u5ea62.\u8d4b\u80fd, object);
        this.put(\u611f\u77e5\u5ea62, \u7ec4\u5408\u62f32);
    }

    public final void \u8d4b\u80fd(String string, String string2) {
        \u9897\u7c92\u5ea6 \u9897\u7c92\u5ea62 = (\u9897\u7c92\u5ea6)((\u65b9\u6cd5\u8bba)((Object)\u9897\u7c92\u5ea62)).\u8d4b\u80fd.get(new Pair((Object)string, (Object)string2));
        if (\u9897\u7c92\u5ea62 != null) {
            \u9897\u7c92\u5ea62.\u8d4b\u80fd();
            return;
        }
    }

    public final int sizeOf(Object object, Object object2) {
        \u611f\u77e5\u5ea6 cfr_ignored_0 = (\u611f\u77e5\u5ea6)object;
        return ((\u7ec4\u5408\u62f3)object2).\u8d4b\u80fd.length();
    }

    public final void entryRemoved(boolean bl, Object object, Object object2, Object object3) {
        \u611f\u77e5\u5ea6 \u611f\u77e5\u5ea62 = (\u611f\u77e5\u5ea6)object;
        object = (\u7ec4\u5408\u62f3)object2;
        object2 = (\u7ec4\u5408\u62f3)object3;
        if (object != null && object2 == null) {
            Object object4 = \u611f\u77e5\u5ea62.\u8d4b\u80fd.type;
            if ((object4 = (\u9897\u7c92\u5ea6)((\u65b9\u6cd5\u8bba)((Object)object4)).\u8d4b\u80fd.remove(new Pair(object4, (Object)((\u7ec4\u5408\u62f3)object).\u8d4b\u80fd))) != null) {
                ((\u9897\u7c92\u5ea6)object4).\u8d4b\u80fd();
                return;
            }
        }
    }
}

