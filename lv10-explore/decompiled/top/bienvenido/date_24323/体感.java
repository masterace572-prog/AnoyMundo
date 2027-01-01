/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  com.android.internal.content.ReferrerIntent
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import com.android.internal.content.ReferrerIntent;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u805a\u5408;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public final class \u4f53\u611f
implements Function1 {
    public final /* synthetic */ \u81ea\u6d3d \u8d4b\u80fd;

    public \u4f53\u611f(\u81ea\u6d3d \u81ea\u6d3d2) {
        this.\u8d4b\u80fd = \u81ea\u6d3d2;
    }

    /*
     * Unable to fully structure code
     */
    public final Object invoke(Object var1_1) {
        this = (List)this.\u8d4b\u80fd.\u8d4b\u80fd(var1_1);
        var2_3 = this.size();
        for (var1_2 = 0; var1_2 < var2_3; ++var1_2) {
            block14: {
                block13: {
                    var3_4 = (Intent)this.get(var1_2);
                    var4_5 = \u805a\u5408.\u8d4b\u80fd(var3_4);
                    if (var4_5 == null) continue;
                    if (!\u62bd\u8c61.\u8d4b\u80fd) ** GOTO lbl28
                    v0 = var4_5;
                    v1 = v0;
                    v2 = v0;
                    var5_6 = (Intent)v1.getFirst();
                    var6_7 = (String)v2.getThird();
                    if (var6_7 != null) break block13;
                    var6_7 = ((ReferrerIntent)var3_4).mReferrer;
                }
                var4_5 = new ReferrerIntent(var5_6, var6_7);
                break block14;
lbl28:
                // 1 sources

                var4_5 = (Intent)var4_5.getFirst();
            }
            try {
                this.set(var1_2, var4_5);
            }
            catch (Throwable v3) {
                break;
            }
            continue;
        }
        return Unit.INSTANCE;
    }
}

