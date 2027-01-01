/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import java.util.concurrent.Callable;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u4f18\u5148\u7ea7;

public final class \u4e0b\u9650
implements Callable,
Comparable {
    public Object \u8d4b\u80fd;

    public final Object call() {
        return this.\u8d4b\u80fd;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final int compareTo(Object var1_1) {
        try {
            if (var1_1 instanceof Class) {
                this.\u8d4b\u80fd = var1_1;
                return 1;
            }
            if (var1_1 instanceof String == false) return 0;
            if (StringsKt.startsWith$default((String)((String)var1_1), (String)"deps:", (boolean)false, (int)2, null)) {
                this.\u8d4b\u80fd = "7323";
                return 1;
            }
            if (!StringsKt.startsWith$default((String)((String)var1_1), (String)"marco:", (boolean)false, (int)2, null)) ** GOTO lbl21
            v0 = this;
            v1 = var1_1;
            v2 = v1;
            v3 = v1;
        }
        catch (Exception v4) {
            return 0;
        }
        \u4f18\u5148\u7ea7.\u8d4b\u80fd(((String)v2).substring(6));
        v0.\u8d4b\u80fd = v3;
        return 1;
lbl21:
        // 1 sources

        var2_2 = ((Class)this.\u8d4b\u80fd).getDeclaredMethods();
        var3_3 = 0;
        var4_4 = var2_2.length;
        while (var3_3 < var4_4) {
            var5_5 = var2_2[var3_3];
            {
                if (Intrinsics.areEqual((Object)var5_5.getName(), (Object)var1_1) && (var5_5.getModifiers() & 256) != 0) {
                    this.\u8d4b\u80fd = var5_5;
                    return 1;
                }
                ++var3_3;
            }
        }
        return 0;
    }
}

