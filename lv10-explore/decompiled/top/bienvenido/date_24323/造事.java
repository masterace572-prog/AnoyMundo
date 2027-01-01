/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.hardware.display.DisplayManagerGlobal
 */
package top.bienvenido.date_24323;

import android.hardware.display.DisplayManagerGlobal;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u9020\u4e8b
extends \u96c6\u6210 {
    public static final \u9020\u4e8b \u6293\u624b = new \u9020\u4e8b();

    @Override
    public final void \u8d4b\u80fd() {
        \u81ea\u6d3d \u81ea\u6d3d2;
        Object object;
        ((\u96c6\u6210)this).\u8d4b\u80fd = \u672c\u6211.\u4e2d\u53f0;
        Object object2 = \u771f\u9999.\u6293\u624b(DisplayManagerGlobal.class, "getInstance").\u8d4b\u80fd((Object)null, new Object[0]);
        if (object2 == null || (object = (\u81ea\u6d3d2 = \u771f\u9999.\u8d4b\u80fd(DisplayManagerGlobal.class, "mDm")).\u8d4b\u80fd(object2)) == null || (this = ((\u96c6\u6210)this).\u8d4b\u80fd("display", object)) == null) {
            return;
        }
        \u81ea\u6d3d2.\u8d4b\u80fd(object2, ((\u51fa\u51fb)this).\u95ed\u73af);
    }
}

