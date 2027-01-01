/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.util.List;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u8d77\u98de;

public final class \u786e\u8ba4
implements Function1 {
    public final \u8d77\u98de \u8d4b\u80fd;

    public \u786e\u8ba4() {
        \u8d77\u98de \u8d77\u98de2;
        \u8d77\u98de \u8d77\u98de3 = \u8d77\u98de2;
        \u8d77\u98de2 = new \u8d77\u98de("mList");
        v1.\u8d4b\u80fd = \u8d77\u98de3;
    }

    public final Object invoke(Object object) {
        \u786e\u8ba4 \u786e\u8ba42 = \u786e\u8ba43;
        \u786e\u8ba4 \u786e\u8ba43 = (ParceledListSlice)object;
        return (List)\u786e\u8ba42.\u8d4b\u80fd.\u6293\u624b.\u8d4b\u80fd(\u786e\u8ba43);
    }
}

