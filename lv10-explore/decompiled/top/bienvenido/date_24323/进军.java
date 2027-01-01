/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Pair
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import kotlin.Pair;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u5782\u76f4;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u672c\u5206;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u91cd\u78c5;

public final class \u8fdb\u519b
extends \u81ea\u6d3d {
    public final /* synthetic */ String \u6293\u624b;
    public final /* synthetic */ \u8d77\u98de \u4e2d\u53f0;

    public \u8fdb\u519b(String string, \u8d77\u98de \u8d77\u98de2) {
        this.\u6293\u624b = string;
        this.\u4e2d\u53f0 = \u8d77\u98de2;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object) {
        if ((this = ((\u8fdb\u519b)this).\u6293\u624b(object)) != null) {
            return this.\u8d4b\u80fd(object);
        }
        return null;
    }

    @Override
    public final void \u8d4b\u80fd(Object object, Object object2) {
        if ((this = ((\u8fdb\u519b)this).\u6293\u624b(object)) == null) {
            return;
        }
        this.\u8d4b\u80fd(object, object2);
    }

    /*
     * Unable to fully structure code
     */
    public final \u81ea\u6d3d \u6293\u624b(Object var1_1) {
        block26: {
            block27: {
                block25: {
                    block24: {
                        if (var1_1 == null) {
                            return null;
                        }
                        v0 = var1_1;
                        var1_1 = this.\u6293\u624b;
                        var2_2 = v0.getClass();
                        while (true) {
                            if (Intrinsics.areEqual(var2_2, Object.class)) break;
                            var3_4 = var2_2.getDeclaredField((String)var1_1);
                            try {
                                var3_4.setAccessible(true);
                                break block24;
                            }
                            catch (Exception v1) {
                                if ((var2_2 = var2_2.getSuperclass()) != null) continue;
                            }
                            break;
                        }
                        var3_4 = null;
                    }
                    if (var3_4 == null) {
                        return null;
                    }
                    if ((var3_4.getModifiers() & 8) != 0) break block25;
                    {
                        catch (Throwable v2) {
                            return null;
                        }
                    }
                    if (!var3_4.getType().isPrimitive()) ** GOTO lbl53
                }
                var1_1 = \u62a4\u57ce\u6cb3.\u4e2d\u53f0;
                if (var1_1 == null) break block26;
                if ((var3_4.getModifiers() & 24) != 24) break block26;
                if (!var3_4.getType().isPrimitive()) break block27;
                var1_1 = \u81ea\u6d3d.\u8d4b\u80fd;
                ** GOTO lbl57
            }
            var1_1 = (Pair)var1_1.invoke((Object)var3_4);
            var2_2 = v3;
            v3 = new \u672c\u5206((Pair)var1_1);
            var1_1 = var2_2;
            ** GOTO lbl57
        }
        var1_1 = v4;
        v4 = new \u91cd\u78c5(var3_4);
        ** GOTO lbl57
lbl53:
        // 1 sources

        var2_3 = \u62a4\u57ce\u6cb3.\u6293\u624b.objectFieldOffset(var3_4);
        var1_1 = v5;
        v5 = new \u5782\u76f4(var2_3);
lbl57:
        // 4 sources

        this.\u4e2d\u53f0.\u6293\u624b = var1_1;
        return var1_1;
    }
}

