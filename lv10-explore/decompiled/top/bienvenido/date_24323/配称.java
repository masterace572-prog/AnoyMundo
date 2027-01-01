/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.nfc.NfcAdapter
 */
package top.bienvenido.date_24323;

import android.content.Context;
import android.nfc.NfcAdapter;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u914d\u79f0
extends \u96c6\u6210 {
    public static final \u914d\u79f0 \u6293\u624b = new \u914d\u79f0();

    @Override
    public final void \u8d4b\u80fd() {
        \u81ea\u6d3d \u81ea\u6d3d2;
        block3: {
            block2: {
                Object object = NfcAdapter.getDefaultAdapter((Context)\u98ce\u53e3.\u8d4b\u80fd);
                if (object == null || (object = (\u81ea\u6d3d2 = \u771f\u9999.\u8d4b\u80fd(NfcAdapter.class, "sService")).\u8d4b\u80fd(object)) == null) break block2;
                ((\u96c6\u6210)this).\u8d4b\u80fd = \u672c\u6211.\u4e2d\u53f0;
                if ((this = ((\u96c6\u6210)this).\u8d4b\u80fd("nfc", object)) != null) break block3;
            }
            return;
        }
        \u81ea\u6d3d2.\u8d4b\u80fd((Object)null, ((\u51fa\u51fb)this).\u95ed\u73af);
    }
}

