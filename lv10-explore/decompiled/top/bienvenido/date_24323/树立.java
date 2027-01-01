/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.ConnectivityManager
 *  android.net.Network
 *  android.net.ProxyInfo
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.ProxyInfo;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u6811\u7acb
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block7: {
            Object object2;
            try {
                object2 = \u6c34\u4f4d.\u7ed9\u5230;
            }
            catch (Exception exception) {}
            if (((String)object2).length() <= 0) break block7;
            Object[] objectArray2 = objectArray;
            Network network = ConnectivityManager.getProcessDefaultNetwork();
            if (!Intrinsics.areEqual((Object)objectArray2[0], (Object)network)) break block7;
            object2 = URI.create((String)object2);
            return ProxyInfo.buildDirectProxy((String)((URI)object2).getHost(), (int)((URI)object2).getPort(), (List)CollectionsKt.listOf((Object[])new String[]{"*.cn", "localhost", "127.*", "[::1]", "0.0.0.0", "[::0]"}));
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

