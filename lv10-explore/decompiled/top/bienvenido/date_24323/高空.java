/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.net.ProxyInfo
 *  android.os.Parcelable
 *  kotlin.Result
 *  kotlin.ResultKt
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.net.ProxyInfo;
import android.os.Parcelable;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u5408\u529b;

public abstract class \u9ad8\u7a7a {
    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(String object, String string, String string2) {
        block7: {
            Throwable throwable2;
            block6: {
                ProxyInfo proxyInfo;
                Object object2;
                try {
                    object2 = object;
                }
                catch (Throwable throwable2) {
                    break block6;
                }
                if (((String)object2).length() == 0) {
                    proxyInfo = ProxyInfo.buildDirectProxy((String)"", (int)0, (List)Collections.EMPTY_LIST);
                } else {
                    object = URI.create((String)object);
                    proxyInfo = ProxyInfo.buildDirectProxy((String)((URI)object).getHost(), (int)((URI)object).getPort(), (List)CollectionsKt.listOf((Object[])new String[]{"*.cn", "localhost", "127.*", "[::1]", "0.0.0.0", "[::0]"}));
                }
                object = proxyInfo;
                object = Result.constructor-impl((Object)\u5408\u529b.\u6293\u624b.\u6293\u624b(new Intent("android.intent.action.PROXY_CHANGE").addFlags(0x24000000).putExtra("android.intent.extra.PROXY_INFO", (Parcelable)object).setPackage(string), string2));
                break block7;
            }
            object = Result.constructor-impl((Object)ResultKt.createFailure((Throwable)throwable2));
        }
        Result.exceptionOrNull-impl((Object)object);
    }
}

