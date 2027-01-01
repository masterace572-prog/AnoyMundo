/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.view.inputmethod.EditorInfo
 */
package top.bienvenido.date_24323;

import android.view.inputmethod.EditorInfo;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5212\u6c34;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6478\u9c7c;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u7eb5\u5411;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u4f17\u7b79
extends \u96c6\u6210 {
    public static final \u4f17\u7b79 \u6293\u624b = new \u4f17\u7b79();

    @Override
    public final void \u8d4b\u80fd() {
        \u7eb5\u5411 \u7eb5\u54112;
        \u4f17\u7b79 \u4f17\u7b792 = object;
        Object object = \u7eb5\u54112;
        \u4f17\u7b792.\u8d4b\u80fd = new \u7eb5\u5411(EditorInfo.class, new \u6478\u9c7c((Object)\u5212\u6c34.\u8d4b\u80fd));
        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("input_method", (\u89e6\u8fbe)object, null)) == null) {
            return;
        }
        if (\u62bd\u8c61.\u540c\u6b65) {
            \u771f\u9999.\u8d4b\u80fd("android.view.inputmethod.IInputMethodManagerGlobalInvoker", "sServiceCache").\u8d4b\u80fd((Object)null, ((\u51fa\u51fb)object).\u95ed\u73af);
            return;
        }
        Object object2 = object;
        object = \u98ce\u53e3.\u8d4b\u80fd.getSystemService("input_method");
        Object object3 = ((\u51fa\u51fb)object2).\u95ed\u73af;
        new \u8d77\u98de((String)"mService").\u6293\u624b.\u8d4b\u80fd(object, object3);
    }
}

