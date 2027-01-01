/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.Signature
 *  android.os.Binder
 *  android.os.IInterface
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Binder;
import android.os.IInterface;
import java.lang.reflect.Proxy;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u8d77\u98de;

public abstract class \u780d\u4e00\u5200 {
    public static final \u8d77\u98de \u8d4b\u80fd = new \u8d77\u98de("mPM");

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static Object \u8d4b\u80fd(Context object) {
        Object object2;
        PackageManager packageManager;
        block18: {
            block17: {
                block16: {
                    block15: {
                        if (Intrinsics.areEqual((Object)PackageInfo.CREATOR.getClass().getClassLoader(), (Object)PackageInfo.class.getClassLoader())) break block15;
                        return null;
                    }
                    if (Intrinsics.areEqual((Object)Signature.CREATOR.getClass().getClassLoader(), (Object)Signature.class.getClassLoader())) break block16;
                    return null;
                }
                Object object3 = object;
                \u8d77\u98de \u8d77\u98de2 = \u8d4b\u80fd;
                try {
                    packageManager = object3.getApplicationContext().getPackageManager();
                }
                catch (Exception exception) {
                    return null;
                }
                if (!Intrinsics.areEqual((Object)packageManager.getClass().getClassLoader(), (Object)PackageManager.class.getClassLoader())) {
                    return null;
                }
                if (packageManager == null) {
                    return null;
                }
                try {
                    object2 = \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(packageManager);
                    if (object2 != null) break block17;
                    return null;
                }
                catch (Exception exception) {
                    return null;
                }
            }
            if (!(object2 instanceof IInterface)) return object2;
            packageManager = ((IInterface)object2).asBinder();
            if (Intrinsics.areEqual((Object)packageManager.getClass().getClassLoader(), (Object)Binder.class.getClassLoader())) break block18;
            return null;
        }
        if (!Proxy.isProxyClass(packageManager.getClass())) return object2;
        return null;
    }
}

