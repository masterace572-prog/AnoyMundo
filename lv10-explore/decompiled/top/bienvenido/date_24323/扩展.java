/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.ComponentInfo
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u51b7\u542f\u52a8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u6269\u5c55 {
    public static final \u6269\u5c55 \u8d4b\u80fd = new \u6269\u5c55();

    public static boolean \u8d4b\u80fd(ApplicationInfo applicationInfo) {
        block5: {
            block6: {
                try {
                    if (!Intrinsics.areEqual((Object)applicationInfo.packageName, (Object)\u6c34\u4f4d.\u6293\u624b)) break block5;
                }
                catch (Throwable throwable) {}
                ApplicationInfo applicationInfo2 = applicationInfo;
                applicationInfo.packageName = \u6c34\u4f4d.\u6293\u624b;
                applicationInfo.uid = \u98ce\u53e3.\u4e2d\u53f0;
                applicationInfo.enabled = true;
                String string = \u6c34\u4f4d.\u843d\u5730;
                applicationInfo2.dataDir = string;
                if (!\u62bd\u8c61.\u4e2d\u53f0) break block6;
                applicationInfo.deviceProtectedDataDir = string;
                \u51b7\u542f\u52a8.\u7ed9\u5230.\u8d4b\u80fd((Object)applicationInfo, (Object)string);
                break block5;
            }
            return true;
        }
        return false;
    }

    public static void \u8d4b\u80fd(ComponentInfo[] componentInfoArray, ApplicationInfo applicationInfo) {
        if (componentInfoArray != null) {
            int n = componentInfoArray.length;
            for (int i = 0; i < n; ++i) {
                componentInfoArray[i].applicationInfo = applicationInfo;
            }
        }
    }
}

