/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.IAccountAuthenticator
 *  android.accounts.IAccountAuthenticator$Stub
 *  android.accounts.IAccountManagerResponse
 *  android.content.ClipData
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.ServiceConnection
 *  android.content.pm.ComponentInfo
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountManagerResponse;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ComponentInfo;
import android.os.Bundle;
import android.os.IBinder;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u78b0\u4e00\u4e0b;
import top.bienvenido.date_24323.\u8d4b\u80fd;
import top.bienvenido.date_24323.\u9884\u8a00;
import top.bienvenido.mundo.common.ext.MundoAccountSession;
import top.bienvenido.mundo.common.ext.MundoServiceConnection;

public abstract class \u5f00\u573a\u5b50
extends MundoAccountSession
implements IBinder.DeathRecipient,
ServiceConnection {
    public static final \u78b0\u4e00\u4e0b \u54cd\u5e94 = new \u78b0\u4e00\u4e0b();
    public final String \u8d4b\u80fd;
    public final boolean \u6293\u624b;
    public final boolean \u4e2d\u53f0;
    public final String \u95ed\u73af;
    public final boolean \u843d\u5730;
    public final boolean \u6f0f\u6597;
    public IAccountManagerResponse \u6c89\u6dc0;
    public IAccountAuthenticator \u7ed9\u5230;
    public final MundoServiceConnection \u5e73\u53f0;

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public \u5f00\u573a\u5b50(IAccountManagerResponse iAccountManagerResponse, String object, boolean bl, boolean bl2, String string, boolean bl3, boolean bl4) {
        block5: {
            void var7_9;
            void var6_8;
            void var5_7;
            void var4_6;
            \u5f00\u573a\u5b50 \u5f00\u573a\u5b502 = this;
            this.\u8d4b\u80fd = object;
            this.\u6293\u624b = bl;
            this.\u4e2d\u53f0 = var4_6;
            this.\u95ed\u73af = var5_7;
            this.\u843d\u5730 = var6_8;
            this.\u6f0f\u6597 = var7_9;
            \u5f00\u573a\u5b502.\u6c89\u6dc0 = iAccountManagerResponse;
            \u5f00\u573a\u5b502.\u5e73\u53f0 = new MundoServiceConnection(this);
            object = \u54cd\u5e94;
            int n = ((Object)((Object)this)).toString().hashCode();
            synchronized (object) {
                ((\u78b0\u4e00\u4e0b)object).\u8d4b\u80fd.\u8d4b\u80fd(n, (Object)this);
                // MONITOREXIT @DISABLED, blocks:[0, 2] lbl16 : MonitorExitStatement: MONITOREXIT : object
                if (iAccountManagerResponse == null) break block5;
            }
            try {
                iAccountManagerResponse.asBinder().linkToDeath((IBinder.DeathRecipient)this, 0);
                return;
            }
            catch (Exception exception) {
                this.\u6c89\u6dc0 = null;
                this.\u54cd\u5e94();
                return;
            }
        }
    }

    public static void \u8d4b\u80fd(Bundle bundle) {
        if ((bundle = (Intent)bundle.getParcelable("intent")) != null && bundle.getClipData() == null) {
            bundle.setClipData(ClipData.newPlainText(null, null));
            return;
        }
    }

    public final IAccountManagerResponse \u540c\u6b65() {
        IAccountManagerResponse iAccountManagerResponse = this.\u6c89\u6dc0;
        if (iAccountManagerResponse == null) {
            this.\u54cd\u5e94();
            return null;
        }
        this.\u54cd\u5e94();
        return iAccountManagerResponse;
    }

    public final void binderDied() {
        this.\u6c89\u6dc0 = null;
        this.\u54cd\u5e94();
    }

    public final void \u5e73\u53f0() {
        \u683c\u5c40.\u6293\u624b.getClass();
        \u9884\u8a00 \u9884\u8a002 = (\u9884\u8a00)((Object)\u683c\u5c40.\u4e2d\u53f0.\u6293\u624b.get(this.\u8d4b\u80fd));
        if (\u9884\u8a002 != null) {
            Intent intent;
            Intent intent2 = intent;
            intent2("android.accounts.AccountAuthenticator");
            intent.setComponent(\u6253\u78e8.\u8d4b\u80fd((ComponentInfo)\u9884\u8a002.\u8d4b\u80fd));
            if (\u5408\u529b.\u6293\u624b.\u6293\u624b(intent2, (IBinder)this.\u5e73\u53f0, "0") != -1) {
                return;
            }
        }
        this.onError(1, "bind failure");
    }

    public final void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        this.\u7ed9\u5230 = IAccountAuthenticator.Stub.asInterface((IBinder)iBinder);
        try {
            this.\u5bf9\u9f50();
            return;
        }
        catch (Exception exception) {
            this.onError(1, "remote exception");
            return;
        }
    }

    public final void onServiceDisconnected(ComponentName componentName) {
        if ((this = this.\u540c\u6b65()) != null) {
            try {
                this.onError(1, "disconnected");
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
    }

    public abstract void \u5bf9\u9f50();

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void onResult(Bundle var1_2) {
        block27: {
            block24: {
                block23: {
                    if (var1_2 == null) break block27;
                    v0 = var1_2;
                    var2_3 = v0.getBoolean("booleanResult", false);
                    var3_8 = v0.containsKey("authAccount") != false && var1_2.containsKey("accountType") != false;
                    var2_3 = this.\u6f0f\u6597 != false && (var2_3 != false || var3_8 != false);
                    if (!var2_3 && !this.\u843d\u5730) break block27;
                    v1 = this;
                    var3_9 = v1.\u95ed\u73af;
                    var4_12 = v1.\u8d4b\u80fd;
                    \u683c\u5c40.\u6293\u624b.getClass();
                    try {
                        var5_13 = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
lbl14:
                        // 2 sources

                        while (var5_13.hasNext()) {
                            var6_14 = ((\u8d4b\u80fd)var5_13.next()).\u8d4b\u80fd;
                            ** GOTO lbl-1000
                        }
                        break block23;
                    }
                    catch (Exception v2) {
                        ** GOTO lbl21
                    }
lbl-1000:
                    // 1 sources

                    {
                        if (!Intrinsics.areEqual((Object)var6_14.type, (Object)var4_12) || !Intrinsics.areEqual((Object)var6_14.name, (Object)var3_9)) ** GOTO lbl14
lbl21:
                        // 2 sources

                        var3_10 = true;
                        break block24;
                    }
                }
                var3_10 = false;
            }
            if (var2_3 && var3_10) {
                var2_4 = \u683c\u5c40.\u6293\u624b;
                var5_13 = this.\u95ed\u73af;
                if (var5_13 == null) {
                    var5_13 = "com.google";
                }
                var4_12 = new Account((String)var5_13, this.\u8d4b\u80fd);
                var2_4.getClass();
                try {
                    for (Object var5_13 : \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd) {
                        if (!Intrinsics.areEqual((Object)var5_13.\u8d4b\u80fd, (Object)var4_12)) continue;
                        var5_13.\u843d\u5730 = System.currentTimeMillis();
                        break;
                    }
                }
                catch (Exception v3) {}
            }
            if (this.\u843d\u5730) {
                block26: {
                    var2_5 = -1L;
                    if (var3_10) {
                        var2_6 = \u683c\u5c40.\u6293\u624b;
                        var4_12 = this.\u95ed\u73af;
                        if (var4_12 == null) {
                            var4_12 = "com.google";
                        }
                        var3_11 = new Account((String)var4_12, this.\u8d4b\u80fd);
                        var2_6.getClass();
                        try {
                            for (Object var4_12 : \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd) {
                                if (!Intrinsics.areEqual((Object)var4_12.\u8d4b\u80fd, (Object)var3_11)) continue;
                                var2_5 = var4_12.\u843d\u5730;
                                break block26;
                            }
                        }
                        catch (Exception v4) {}
                        var2_5 = -1L;
                    }
                }
                var1_2.putLong("lastAuthenticatedTime", var2_5);
            }
        }
        if (var1_2 != null) {
            \u5f00\u573a\u5b50.\u8d4b\u80fd(var1_2);
        }
        var2_7 = this.\u6293\u624b != false && var1_2 != null && var1_2.containsKey("intent") != false ? this.\u6c89\u6dc0 : this.\u540c\u6b65();
        if (var2_7 == null) return;
        if (var1_2 != null) ** GOTO lbl-1000
        try {
            var2_7.onError(5, "null bundle returned");
            return;
        }
        catch (Exception v5) {
            return;
        }
lbl-1000:
        // 1 sources

        {
            if (this.\u4e2d\u53f0) {
                var1_2.remove("authtoken");
            }
            if (var1_2.getInt("errorCode", -1) > 0) {
                v6 = var1_2;
                var0_1 = v6.getInt("errorCode");
                var2_7.onError(var0_1, v6.getString("errorMessage"));
                return;
            }
            var2_7.onResult(var1_2);
        }
    }

    @Override
    public final void onRequestContinued() {
    }

    @Override
    public final void onError(int n, String string) {
        if ((this = this.\u540c\u6b65()) != null) {
            try {
                this.onError(n, string);
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u54cd\u5e94() {
        block4: {
            \u78b0\u4e00\u4e0b \u78b0\u4e00\u4e0b2 = \u54cd\u5e94;
            int n = ((Object)((Object)this)).toString().hashCode();
            synchronized (\u78b0\u4e00\u4e0b2) {
                // MONITOREXIT @DISABLED, blocks:[0, 1] lbl5 : MonitorExitStatement: MONITOREXIT : \u78b0\u4e00\u4e0b2
                if (!\u78b0\u4e00\u4e0b2.\u8d4b\u80fd.\u6293\u624b(n)) {
                    return;
                }
                \u78b0\u4e00\u4e0b2 = this.\u6c89\u6dc0;
                if (\u78b0\u4e00\u4e0b2 == null) break block4;
            }
            \u78b0\u4e00\u4e0b2.asBinder().unlinkToDeath((IBinder.DeathRecipient)this, 0);
            this.\u6c89\u6dc0 = null;
        }
        if (this.\u7ed9\u5230 == null) return;
        this.\u7ed9\u5230 = null;
        \u5408\u529b.\u6293\u624b.\u4e2d\u53f0((IBinder)this.\u5e73\u53f0);
    }
}

