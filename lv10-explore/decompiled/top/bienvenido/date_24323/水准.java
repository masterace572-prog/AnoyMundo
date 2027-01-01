/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import top.bienvenido.date_24323.\u5361\u4f4d;

public final class \u6c34\u51c6
implements IBinder.DeathRecipient {
    public final /* synthetic */ IBinder \u8d4b\u80fd;
    public final /* synthetic */ \u5361\u4f4d \u6293\u624b;

    public \u6c34\u51c6(IBinder iBinder, \u5361\u4f4d \u5361\u4f4d2) {
        this.\u8d4b\u80fd = iBinder;
        this.\u6293\u624b = \u5361\u4f4d2;
    }

    public final void binderDied() {
        try {
            \u6c34\u51c6 \u6c34\u51c62 = this;
            \u6c34\u51c6 \u6c34\u51c63 = \u6c34\u51c62;
            \u6c34\u51c62.\u8d4b\u80fd.unlinkToDeath((IBinder.DeathRecipient)this, 0);
        }
        catch (Exception exception) {
            return;
        }
        \u6c34\u51c63.\u6293\u624b.\u4e2d\u53f0 = null;
    }
}

