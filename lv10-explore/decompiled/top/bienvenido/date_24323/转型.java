/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Binder
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Process
 */
package top.bienvenido.date_24323;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u54c1\u724c;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u75d2\u70b9;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.date_24323.\u9ad8\u5730;

public final class \u8f6c\u578b
extends Binder {
    public static final \u8f6c\u578b \u8d4b\u80fd;
    public static final Bundle \u6293\u624b;

    static {
        \u8f6c\u578b \u8f6c\u578b2;
        \u8f6c\u578b \u8f6c\u578b3 = \u8f6c\u578b2;
        \u8d4b\u80fd = new \u8f6c\u578b();
        Bundle bundle = new Bundle();
        Binder binder = \u516c\u5173.\u6293\u624b;
        bundle.putBinder(binder.getInterfaceDescriptor(), (IBinder)binder);
        binder = \u8fb9\u754c.\u6293\u624b;
        bundle.putBinder(binder.getInterfaceDescriptor(), (IBinder)binder);
        binder = \u5408\u529b.\u6293\u624b;
        bundle.putBinder(binder.getInterfaceDescriptor(), (IBinder)binder);
        binder = \u75d2\u70b9.\u6293\u624b;
        bundle.putBinder(binder.getInterfaceDescriptor(), (IBinder)binder);
        binder = \u683c\u5c40.\u6293\u624b;
        bundle.putBinder(binder.getInterfaceDescriptor(), (IBinder)binder);
        bundle.putBinder("https://www.62v.net/jnative/binder", (IBinder)\u8f6c\u578b3);
        bundle.putInt(Integer.TYPE.getName(), Process.myPid());
        \u6293\u624b = bundle;
    }

    public final String getInterfaceDescriptor() {
        return "https://www.62v.net/jnative/binder";
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive exception aggregation
     */
    public final boolean onTransact(int var1_4, Parcel var2_6, Parcel var3_7, int var4_8) {
        block14: {
            block13: {
                if (var1_4 != 7001) break block14;
                v0 = var2_6 /* !! */ .readLong();
                var0_1 = (int)((v0 & -4294967296L) >>> 32);
                var1_5 = \u9ad8\u5730.\u4e2d\u53f0;
                ** synchronized (var1_5)
lbl-1000:
                // 1 sources

                {
                    v1 = var1_5.\u8d4b\u80fd.\u8d4b\u80fd((int)(v0 & 0xFFFFFFFFL));
                }
                var2_6 /* !! */  = (\u54c1\u724c)v1;
                var4_8 = -1;
                if (var2_6 /* !! */  == null) ** GOTO lbl31
                var0_2 = (\u54c1\u724c)var1_5.\u8d4b\u80fd(var0_1);
                if (var0_2 == null) ** GOTO lbl31
                try {
                    block15: {
                        if (var0_2.\u8d4b\u80fd.hashCode() != var2_6 /* !! */ .\u8d4b\u80fd.hashCode()) break block15;
                        v2 = \u98ce\u53e3.\u4e2d\u53f0;
lbl21:
                        // 2 sources

                        while (true) {
                            var4_8 = v2;
                            ** GOTO lbl31
                            break;
                        }
                    }
                    var4_8 = var2_6 /* !! */ .\u6f0f\u6597;
                }
                catch (Exception v3) {}
                if (var4_8 == var0_2.\u6f0f\u6597) {
                    v2 = \u98ce\u53e3.\u4e2d\u53f0;
                    ** continue;
                }
lbl31:
                // 5 sources

                var3_7.writeInt(var4_8);
                break block13;
                {
                    catch (Throwable var0_3) {
                        throw var0_3;
                    }
                }
            }
            return true;
        }
        return super.onTransact(var1_4, var2_6 /* !! */ , var3_7, var4_8);
    }
}

