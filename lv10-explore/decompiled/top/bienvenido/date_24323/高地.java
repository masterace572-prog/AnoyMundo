/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.pm.ApplicationInfo
 *  android.net.Uri
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 *  android.os.Process
 *  kotlin.Triple
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.IBinder;
import android.os.Process;
import java.io.Serializable;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u52a9\u529b;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u54c1\u724c;
import top.bienvenido.date_24323.\u5934\u90e8;
import top.bienvenido.date_24323.\u5dee\u5f02\u5316;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u6fc0\u6d3b;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u78b0\u4e00\u4e0b;
import top.bienvenido.date_24323.\u84dd\u6d77;
import top.bienvenido.date_24323.\u8f6c\u578b;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u9635\u5730;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.initialize.MNative;
import top.bienvenido.mundo.manifest.MundoService$Companion$STUB;

public abstract class \u9ad8\u5730 {
    public static Triple \u8d4b\u80fd;
    public static final \u78b0\u4e00\u4e0b \u6293\u624b;
    public static final \u78b0\u4e00\u4e0b \u4e2d\u53f0;
    public static final \u78b0\u4e00\u4e0b \u95ed\u73af;
    public static String \u843d\u5730;
    public static int \u6f0f\u6597;

    public static final Unit \u8d4b\u80fd(int n, \u6fc0\u6d3b \u6fc0\u6d3b2, int n2) {
        if (\u6fc0\u6d3b2 == null) {
            return Unit.INSTANCE;
        }
        String cfr_ignored_0 = "Cache stub success -> " + n2;
        Integer n3 = n;
        Integer n4 = n2;
        \u8d4b\u80fd = new Triple((Object)n3, (Object)\u6fc0\u6d3b2, (Object)n4);
        return Unit.INSTANCE;
    }

    public static final void \u6293\u624b(int n) {
        int n2 = n;
        n = 0;
        try {
            \u9ad8\u5730.\u8d4b\u80fd(n2, n != 0, (arg_0, arg_1) -> \u9ad8\u5730.\u8d4b\u80fd(n2, arg_0, arg_1));
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static final void \u6293\u624b(int n, \u54c1\u724c object) {
        String cfr_ignored_0 = "Using cache stub -> " + n;
        \u9ad8\u5730.\u8d4b\u80fd((\u54c1\u724c)object);
        if (\u6f0f\u6597 == 0) {
            for (n = 1; n < 25; ++n) {
                try {
                    object = \u9ad8\u5730.\u6293\u624b.\u8d4b\u80fd;
                }
                catch (Exception exception) {}
                if (\u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object).\u8d4b\u80fd, ((\u6241\u5e73\u5316)object).\u4e2d\u53f0, n) >= 0) {
                    continue;
                }
                break;
            }
            n = 0;
            int n2 = n;
            \u9ad8\u5730.\u8d4b\u80fd(n2);
            \u6f0f\u6597 = n2;
            return;
        }
    }

    public static final Unit \u8d4b\u80fd(\u54c1\u724c \u54c1\u724c2, \u6fc0\u6d3b object, int n) {
        \u54c1\u724c2.\u7ed9\u5230 = object;
        \u54c1\u724c2.\u5e73\u53f0 = n;
        \u9ad8\u5730.\u8d4b\u80fd(\u54c1\u724c2);
        if (\u6f0f\u6597 == 0) {
            int n2;
            for (n2 = 1; n2 < 25; ++n2) {
                try {
                    object = \u9ad8\u5730.\u6293\u624b.\u8d4b\u80fd;
                }
                catch (Exception exception) {}
                if (\u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object).\u8d4b\u80fd, ((\u6241\u5e73\u5316)object).\u4e2d\u53f0, n2) >= 0) {
                    continue;
                }
                break;
            }
            n2 = 0;
            int n3 = n2;
            \u9ad8\u5730.\u8d4b\u80fd(n3);
            \u6f0f\u6597 = n3;
        }
        return Unit.INSTANCE;
    }

    public static final void \u4e2d\u53f0(int n, \u54c1\u724c \u54c1\u724c2) {
        \u9ad8\u5730.\u8d4b\u80fd(n, true, (arg_0, arg_1) -> \u9ad8\u5730.\u8d4b\u80fd(\u54c1\u724c2, arg_0, arg_1));
    }

    public static final void \u4e2d\u53f0(int n) {
        block7: {
            boolean bl;
            block9: {
                block8: {
                    Triple triple;
                    try {
                        triple = \u8d4b\u80fd;
                        if (triple == null) break block7;
                    }
                    catch (Exception exception) {}
                    if (((Number)triple.getFirst()).intValue() != n) break block7;
                    triple = ((\u6fc0\u6d3b)triple.getSecond()).asBinder();
                    if (!triple.isBinderAlive()) break block8;
                    if (!triple.pingBinder()) break block8;
                    bl = true;
                    break block9;
                }
                bl = false;
            }
            if (bl) break block7;
            \u8d4b\u80fd = null;
            \u9ad8\u5730.\u8d4b\u80fd(n);
            return;
        }
    }

    static {
        \u6293\u624b = new \u78b0\u4e00\u4e0b();
        \u4e2d\u53f0 = new \u78b0\u4e00\u4e0b();
        \u95ed\u73af = new \u78b0\u4e00\u4e0b();
        \u843d\u5730 = "";
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(int var0, boolean var1_3, Function2 var2_4) {
        block24: {
            block25: {
                block26: {
                    block22: {
                        block23: {
                            block21: {
                                try {
                                    var3_5 = \u98ce\u53e3.\u8d4b\u80fd;
                                    v0 = var3_5.getContentResolver();
                                    var4_6 = \u98ce\u53e3.\u6293\u624b;
                                    var5_7 = Uri.parse((String)("content://" + (var4_6 + ".provider.stub" + var0)));
                                    v1 = String.valueOf(var0);
                                    var5_7 = null;
                                }
                                catch (Exception v2) {
                                    return;
                                }
                                \u8f6c\u578b.\u8d4b\u80fd.getClass();
                                var6_9 /* !! */  = \u8f6c\u578b.\u6293\u624b;
                                var6_9 /* !! */ .putBoolean("mundo_base_bundle", \u8fb9\u754c.\u6293\u624b.\u5bf9\u6807("com.google.android.gms"));
                                var5_7 = v0.call(var5_7, v1, (String)var5_7, var6_9 /* !! */ );
                                if (var5_7 != null) break block21;
                                var2_4.invoke(null, (Object)0);
                                return;
                            }
                            var6_9 /* !! */  = var5_7.getBinder("user_handler");
                            v3 = var5_7;
                            var5_8 = v3.getInt("user_pid", 0);
                            var7_10 = v3.getBoolean("MundoAppThread", false);
                            if (var6_9 /* !! */  == null) break block22;
                            v4 = var6_9 /* !! */ ;
                            var8_11 = v4.queryLocalInterface("MundoAppThread");
                            if (var8_11 == null) break block23;
                            if (!(var8_11 instanceof \u6fc0\u6d3b)) break block23;
                            var6_9 /* !! */  = (\u6fc0\u6d3b)var8_11;
                        }
                        var8_11 = v5;
                        v5 = new \u52a9\u529b((IBinder)var6_9 /* !! */ );
                        var6_9 /* !! */  = var8_11;
                    }
                    var6_9 /* !! */  = null;
                    if (var6_9 /* !! */  == null) break block24;
                    if (!var7_10) break block25;
                    if (!var1_3) break block26;
                    if (var5_8 == 0) ** GOTO lbl57
                    try {
                        Process.killProcess((int)var5_8);
lbl57:
                        // 1 sources

                        var6_9 /* !! */ .\u6f0f\u6597();
                    }
                    catch (Exception v6) {}
                }
                var0_1 = null;
                var2_4.invoke(var0_1, (Object)var5_8);
                return;
            }
            v7 = var3_5;
            var2_4.invoke((Object)var6_9 /* !! */ , (Object)var5_8);
            v7.startService(new Intent().setComponent(new ComponentName(var4_6, MundoService$Companion$STUB.class.getName() + var0)));
            return;
        }
        var0_2 = null;
        var2_4.invoke(var0_2, (Object)var5_8);
    }

    public static void \u8d4b\u80fd(int n) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u9ad8\u5730.\u6293\u624b(n));
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(int n, \u54c1\u724c \u54c1\u724c2) {
        block7: {
            \u54c1\u724c \u54c1\u724c3;
            int n2;
            try {
                IBinder iBinder;
                Triple triple = \u8d4b\u80fd;
                \u8d4b\u80fd = null;
                if (triple == null || ((Number)triple.getFirst()).intValue() != n || !((iBinder = ((\u6fc0\u6d3b)triple.getSecond()).asBinder()).isBinderAlive() && iBinder.pingBinder())) break block7;
                n2 = n;
                \u54c1\u724c3 = \u54c1\u724c2;
                \u54c1\u724c2.\u5e73\u53f0 = ((Number)triple.getThird()).intValue();
                \u54c1\u724c2.\u7ed9\u5230 = (\u6fc0\u6d3b)triple.getSecond();
            }
            catch (Exception exception) {
                return;
            }
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u9ad8\u5730.\u6293\u624b(n2, \u54c1\u724c3));
            return;
        }
        int n3 = n;
        \u54c1\u724c \u54c1\u724c4 = \u54c1\u724c2;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u9ad8\u5730.\u4e2d\u53f0(n3, \u54c1\u724c4));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(\u54c1\u724c var0) {
        var1_1 = var0.\u7ed9\u5230;
        if (var1_1 != null) ** GOTO lbl-1000
        {
            catch (Exception v0) {
                ** GOTO lbl-1000
            }
        }
        try {}
        catch (Exception v1) {
            return;
        }
        {
            v2 = var0;
            \u9ad8\u5730.\u6293\u624b(v2);
            v2.\u6c89\u6dc0 = false;
            v2.\u54cd\u5e94.open();
            return;
lbl-1000:
            // 1 sources

            {
                var2_3 = var0.\u5e73\u53f0;
                if (var2_3 == 0) ** GOTO lbl-1000
            }
            {
                var3_5 = \u9ad8\u5730.\u4e2d\u53f0;
            }
            {
                ** synchronized (var3_5)
            }
lbl-1000:
            // 1 sources

            {
                try {
                    var3_5.\u8d4b\u80fd.\u8d4b\u80fd(var2_3, var0);
                }
                catch (Throwable var1_2) {}
                {
                    throw var1_2;
                }
            }
        }
lbl-1000:
        // 2 sources

        {
            v3 = var0;
            v4 = var1_1;
            v5 = var0;
            v6 = v5;
            v7 = v5;
            v8 = v5;
            v9 = v5;
            var1_1 = var1_1.asBinder();
        }
        {
            var1_1.linkToDeath((IBinder.DeathRecipient)new \u9635\u5730((IBinder)var1_1, var0), 0);
            var1_1 = v6.\u8d4b\u80fd;
            var2_4 = v7.\u6293\u624b;
            var3_5 = v8.\u4e2d\u53f0;
            var4_6 = v9.\u95ed\u73af;
            v10 = var1_1;
            var1_1 = \u9ad8\u5730.\u843d\u5730;
            v4.\u8d4b\u80fd((String)v10, var2_4, (String)var3_5, var4_6, (String)var1_1);
            v3.\u54cd\u5e94.open();
            return;
        }
lbl-1000:
        // 1 sources

        {
            v11 = var0;
            \u9ad8\u5730.\u6293\u624b(v11);
            v11.\u6c89\u6dc0 = false;
            v11.\u54cd\u5e94.open();
        }
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public static void \u6293\u624b(\u54c1\u724c object) {
        Object object2 = object;
        \u5408\u529b.\u6293\u624b.\u8d4b\u80fd((\u54c1\u724c)object);
        \u78b0\u4e00\u4e0b \u78b0\u4e00\u4e0b2 = \u6293\u624b;
        int n = ((\u54c1\u724c)object).\u843d\u5730;
        // MONITORENTER : \u78b0\u4e00\u4e0b2
        {
            catch (Exception exception) {
                return;
            }
        }
        \u78b0\u4e00\u4e0b2.\u8d4b\u80fd.\u6293\u624b(n);
        \u4e2d\u53f0.\u6293\u624b(((\u54c1\u724c)object).\u5e73\u53f0);
        \u78b0\u4e00\u4e0b \u78b0\u4e00\u4e0b3 = \u95ed\u73af;
        object = ((\u54c1\u724c)object).\u4e2d\u53f0;
        int n2 = ((String)object).hashCode() + ((\u54c1\u724c)object).\u6293\u624b.hashCode();
        \u78b0\u4e00\u4e0b3.\u6293\u624b(n2);
        \u516c\u5173.\u6293\u624b.getClass();
        \u516c\u5173.\u8d4b\u80fd((\u54c1\u724c)object2);
        return;
        catch (Throwable throwable) {
            // MONITOREXIT : \u78b0\u4e00\u4e0b2
            throw throwable;
        }
    }

    public static \u54c1\u724c \u6293\u624b(String object, String string, String string2) {
        \u54c1\u724c \u54c1\u724c2 = \u9ad8\u5730.\u8d4b\u80fd(string, string2);
        if (\u54c1\u724c2 == null) {
            if ((object = \u9ad8\u5730.\u8d4b\u80fd((String)object, string, string2)) != null) {
                Object object2 = object;
                ((\u54c1\u724c)object2).\u54cd\u5e94.block(10000L);
                if (((\u54c1\u724c)object2).\u6c89\u6dc0) {
                    return object;
                }
                return null;
            }
            return null;
        }
        return \u54c1\u724c2;
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public static \u54c1\u724c \u8d4b\u80fd(String string, String string2) {
        \u78b0\u4e00\u4e0b \u78b0\u4e00\u4e0b2 = \u95ed\u73af;
        int n = string.hashCode();
        n = string2.hashCode() + n;
        // MONITORENTER : \u78b0\u4e00\u4e0b2
        {
            catch (Exception exception) {
                return null;
            }
        }
        Object object = \u78b0\u4e00\u4e0b2.\u8d4b\u80fd.\u8d4b\u80fd(n);
        // MONITOREXIT : \u78b0\u4e00\u4e0b2
        return (\u54c1\u724c)object;
        catch (Throwable throwable) {
            // MONITOREXIT : \u78b0\u4e00\u4e0b2
            throw throwable;
        }
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public static \u54c1\u724c \u8d4b\u80fd(String string, String object, String string2) {
        \u54c1\u724c \u54c1\u724c2;
        int n;
        Object object2;
        Object object3;
        block38: {
            Object object4;
            block37: {
                block36: {
                    \u5dee\u5f02\u5316 \u5dee\u5f02\u53162;
                    \u5934\u90e8 \u5934\u90e82;
                    String string3;
                    \u515c\u5e95 \u515c\u5e952;
                    block35: {
                        boolean bl;
                        try {
                            Object object5 = MNative.\u8d4b\u80fd(15699, null);
                            if (object5 == null) return null;
                            bl = Boolean.parseBoolean(object5.toString());
                        }
                        catch (Throwable throwable) {}
                        return null;
                        if (!bl) {
                            return null;
                        }
                        String string4 = "1235c11252c3956fa5eab4477be72753f17d83d31893aed8f6982430fbe8e868ffb1e9291c214d17ae9150c93231c334f4ffa46820fa62236334cec7ca6d073d";
                        try {
                            object4 = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)string4));
                        }
                        catch (Throwable throwable) {
                            object4 = null;
                        }
                        object4 = (Class)object4;
                        if (object4 != null) break block35;
                        return null;
                    }
                    object3 = (ApplicationInfo)((Class)object4).getConstructor(null).newInstance(null);
                    object3.packageName = string;
                    object3.processName = object;
                    v3.name = string2;
                    \u8fb9\u754c \u8fb9\u754c2 = \u8fb9\u754c.\u6293\u624b;
                    String string5 = string;
                    \u8fb9\u754c2.getClass();
                    try {
                        if (\u8fb9\u754c2.\u5bf9\u6807(string5)) break block36;
                        \u515c\u5e952 = \u8fb9\u754c.\u95ed\u73af;
                        string3 = string;
                    }
                    catch (Exception exception) {}
                    object = \u5934\u90e82;
                    String string6 = string;
                    object2 = \u5dee\u5f02\u53162;
                    \u5dee\u5f02\u53162 = new \u5dee\u5f02\u5316(string2);
                    \u5934\u90e82 = new \u5934\u90e8(string6, (\u5dee\u5f02\u5316)object2);
                    \u515c\u5e952.put(string3, object);
                    \u683c\u5c40.\u6293\u624b.getClass();
                    \u683c\u5c40.\u5e73\u53f0();
                }
                object = (ApplicationInfo)((Class)object4).getConstructor(new Class[]{object4}).newInstance(object3);
                n = \u6f0f\u6597;
                if (n == 0) break block37;
                \u6f0f\u6597 = 0;
                break block38;
            }
            n = 1;
            while (n < 25) {
                object4 = \u9ad8\u5730.\u6293\u624b.\u8d4b\u80fd;
                if (\u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object4).\u8d4b\u80fd, ((\u6241\u5e73\u5316)object4).\u4e2d\u53f0, n) >= 0) {
                    ++n;
                    continue;
                }
                break block38;
            }
            return null;
            catch (Exception exception) {}
            return null;
        }
        if (n == 0) {
            return null;
        }
        Object object6 = object;
        \u8fb9\u754c.\u6293\u624b.getClass();
        {
            catch (Exception exception) {
                return null;
            }
        }
        boolean bl = \u8fb9\u754c.\u4e2d\u53f0.containsKey(string);
        int n2 = \u84dd\u6d77.\u8d4b\u80fd(((ApplicationInfo)object6).packageName, bl);
        object3 = \u54c1\u724c2;
        int n3 = n;
        Object object7 = object3;
        Object object8 = object7;
        Object object9 = object;
        object = ((ApplicationInfo)object9).packageName;
        object2 = ((ApplicationInfo)object9).processName;
        String string7 = ((ApplicationInfo)object9).name;
        object7((String)object, (String)object2, string7, bl, n, n2);
        \u78b0\u4e00\u4e0b \u78b0\u4e00\u4e0b2 = \u6293\u624b;
        \u78b0\u4e00\u4e0b2.\u8d4b\u80fd.\u8d4b\u80fd(n, object3);
        // MONITOREXIT : \u78b0\u4e00\u4e0b2
        int n4 = ((String)object2).hashCode();
        \u95ed\u73af.\u8d4b\u80fd(string7.hashCode() + n4, (\u54c1\u724c)object3);
        \u9ad8\u5730.\u8d4b\u80fd(n3, (\u54c1\u724c)object8);
        return \u54c1\u724c2;
        catch (Throwable throwable) {
            // MONITOREXIT : \u78b0\u4e00\u4e0b2
            throw throwable;
        }
    }

    public static void \u8d4b\u80fd() {
        int n = \u6f0f\u6597;
        if (n != 0) {
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u9ad8\u5730.\u4e2d\u53f0(n));
            return;
        }
    }
}

