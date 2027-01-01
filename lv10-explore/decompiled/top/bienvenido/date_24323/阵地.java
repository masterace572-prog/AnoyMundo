/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import top.bienvenido.date_24323.\u54c1\u724c;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u9ad8\u5730;

public final class \u9635\u5730
implements IBinder.DeathRecipient {
    public final /* synthetic */ IBinder \u8d4b\u80fd;
    public final /* synthetic */ \u54c1\u724c \u6293\u624b;

    public \u9635\u5730(IBinder iBinder, \u54c1\u724c \u54c1\u724c2) {
        this.\u8d4b\u80fd = iBinder;
        this.\u6293\u624b = \u54c1\u724c2;
    }

    public static final void \u8d4b\u80fd(IBinder iBinder, \u9635\u5730 \u9635\u57302, \u54c1\u724c \u54c1\u724c2) {
        \u54c1\u724c \u54c1\u724c3;
        try {
            \u54c1\u724c3 = \u54c1\u724c2;
            iBinder.unlinkToDeath((IBinder.DeathRecipient)\u9635\u57302, 0);
        }
        catch (Exception exception) {
            return;
        }
        \u9ad8\u5730.\u6293\u624b(\u54c1\u724c3);
    }

    public final void binderDied() {
        \u9635\u5730 \u9635\u57302 = this;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u9635\u5730.\u8d4b\u80fd(this.\u8d4b\u80fd, \u9635\u57302, \u9635\u57302.\u6293\u624b));
    }
}

