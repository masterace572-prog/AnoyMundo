/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ProviderInfo
 *  android.os.IBinder
 *  kotlin.Triple
 */
package top.bienvenido.date_24323;

import android.content.pm.ProviderInfo;
import android.os.IBinder;
import kotlin.Triple;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u94fe\u8def;

public abstract class \u56de\u5f52 {
    public static final IBinder \u8d4b\u80fd(String string, ProviderInfo[] providerInfoArray, String[] stringArray, \u7b14\u82af \u7b14\u82af2) {
        String string2 = string;
        string = \u6c34\u4f4d.\u95ed\u73af;
        int n = \u6c34\u4f4d.\u6c89\u6dc0;
        return \u7b14\u82af2.\u8d4b\u80fd(string2, string, providerInfoArray, stringArray, n);
    }

    public static Triple \u8d4b\u80fd(String string) {
        ProviderInfo[] providerInfoArray = new ProviderInfo[1];
        String[] stringArray = new String[1];
        String string2 = string = (IBinder)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u56de\u5f52.\u8d4b\u80fd(string, providerInfoArray, stringArray, arg_0));
        string = stringArray[0];
        return new Triple((Object)string2, (Object)string, (Object)providerInfoArray[0]);
    }
}

