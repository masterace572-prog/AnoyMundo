/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityClient
 *  android.app.ActivityManager
 *  android.app.ActivityManager$RecentTaskInfo
 *  android.app.ActivityManager$RunningTaskInfo
 *  android.app.ActivityTaskManager
 *  android.app.IActivityManager
 *  android.content.ComponentName
 *  android.content.Context
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.ResolveInfo
 *  android.os.Binder
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 *  android.os.Parcelable
 *  android.widget.Toast
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.Unit
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function0
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.ActivityClient;
import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.IActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcelable;
import android.widget.Toast;
import java.io.Serializable;
import java.lang.invoke.LambdaMetafactory;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericDeclaration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0d\u53ef\u63a7;
import top.bienvenido.date_24323.\u4f53\u7cfb;
import top.bienvenido.date_24323.\u52a9\u529b;
import top.bienvenido.date_24323.\u54c1\u724c;
import top.bienvenido.date_24323.\u5fc3\u529b;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6784\u5efa;
import top.bienvenido.date_24323.\u6fc0\u6d3b;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u78b0\u4e00\u4e0b;
import top.bienvenido.date_24323.\u805a\u5408;
import top.bienvenido.date_24323.\u84dd\u6d77;
import top.bienvenido.date_24323.\u8bae\u7a0b;
import top.bienvenido.date_24323.\u8bb2\u6545\u4e8b;
import top.bienvenido.date_24323.\u8c03\u6027;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u9635\u5730;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.date_24323.\u9ad8\u5730;
import top.bienvenido.mundo.common.initialize.MNative;
import top.bienvenido.mundo.manifest.MundoIntermediary;
import top.bienvenido.mundo.manifest.MundoService$Companion$STUB;

public final class \u516c\u5173
extends \u6784\u5efa {
    public static final \u516c\u5173 \u6293\u624b = new \u516c\u5173();
    public static final ConcurrentHashMap \u4e2d\u53f0 = new ConcurrentHashMap();
    public static final \u78b0\u4e00\u4e0b \u95ed\u73af = new \u78b0\u4e00\u4e0b();
    public static final ActivityManager \u843d\u5730 = (ActivityManager)\u98ce\u53e3.\u8d4b\u80fd.getSystemService("activity");
    public static final Function1 \u6f0f\u6597;
    public static Function0 \u6c89\u6dc0;
    public static Function0 \u7ed9\u5230;
    public static Function0 \u5e73\u53f0;
    public static final Function1 \u54cd\u5e94;

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Intent \u8d4b\u80fd(IBinder iBinder, Intent intent, int n, boolean bl) {
        Object object = \u9ad8\u5730.\u6293\u624b;
        synchronized (object) {
            // MONITOREXIT @DISABLED, blocks:[0, 1] lbl4 : MonitorExitStatement: MONITOREXIT : object
            object = (\u54c1\u724c)((\u78b0\u4e00\u4e0b)object).\u8d4b\u80fd.\u8d4b\u80fd(n);
            if (object != null) return \u516c\u5173.\u8d4b\u80fd(iBinder, intent, (\u54c1\u724c)object, bl);
            return null;
        }
    }

    /*
     * Exception decompiling
     */
    @Override
    public final Intent[] \u8d4b\u80fd(IBinder var1_1, Intent[] var2_3, int var3_4) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 9[TRYBLOCK] [9 : 92->104)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    @Override
    public final void \u8d4b\u80fd(Intent intent, String string) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u516c\u5173.\u6f0f\u6597(intent, string));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Intent \u8d4b\u80fd(long var1_5, Intent var3_7) {
        v0 = var1_5;
        var0_1 = (int)((v0 & -4294967296L) >>> 32);
        var1_6 = \u9ad8\u5730.\u6293\u624b;
        ** synchronized (var1_6)
        {
            catch (Exception v1) {
                return null;
            }
        }
lbl-1000:
        // 1 sources

        {
            ** try [egrp 2[TRYBLOCK] [2 : 23->32)] { 
lbl-1000:
            // 1 sources

            {
                catch (Throwable var0_4) {
                    throw var0_4;
                }
            }
lbl-1000:
            // 1 sources

            {
                // MONITOREXIT @DISABLED, blocks:[7, 8] lbl13 : MonitorExitStatement: MONITOREXIT : var1_6
                {
                    var1_6 = (\u54c1\u724c)var1_6.\u8d4b\u80fd.\u8d4b\u80fd((int)(v0 & 0xFFFFFFFFL));
                    var1_6 = var1_6 != null ? var1_6.\u4e2d\u53f0 : null;
                }
                {
                    if (var0_1 == 1) return \u805a\u5408.\u8d4b\u80fd(var3_7, (String)var1_6);
                    if (var0_1 == 2) ** GOTO lbl-1000
                    if (var0_1 != 4 && var0_1 != 5) {
                        return null;
                    }
                    var0_2 = new Intent().setComponent(new ComponentName(\u98ce\u53e3.\u6293\u624b, MundoService.Companion.STUB.class.getName())).putExtra("android.intent.extra.INTENT", (Parcelable)var3_7);
                    if (var1_6 == null) return var0_2;
                    v2 = var0_2;
                    v3 = v2;
                    v2.putExtra("user", (String)var1_6);
                }
                return v3;
lbl-1000:
                // 1 sources

                {
                    v4 = var1_6;
                }
                var0_3 = v5;
                {
                    v5 = new Intent(\u98ce\u53e3.\u8d4b\u80fd, MundoIntermediary.class);
                }
                var2_8 = v6;
                new Bundle().putParcelable("android.intent.extra.INTENT", (Parcelable)var3_7);
                if (v4 == null) return var0_3.putExtras(var2_8);
                var2_8.putString(String.class.getName(), (String)var1_6);
                return var0_3.putExtras(var2_8);
            }
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, IBinder iBinder2) {
        if (!(iBinder2 instanceof \u5fc3\u529b)) {
            return;
        }
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u516c\u5173.\u6293\u624b(iBinder2, iBinder));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final boolean \u6f0f\u6597(String object, String string) {
        int n;
        \u516c\u5173 \u516c\u51732;
        Object object2;
        try {
            object2 = \u84dd\u6d77.\u8d4b\u80fd((String)object);
            if (object2 == null) {
                return false;
            }
        }
        catch (Exception exception) {
            return false;
        }
        {
            \u516c\u51732 = object2;
        }
        {
            object2 = ((ActivityInfo)\u516c\u51732).processName;
        }
        try {
            n = ((String)object2).hashCode();
            n = string.hashCode() + n;
            object = \u9ad8\u5730.\u95ed\u73af.\u8d4b\u80fd;
        }
        catch (Exception exception) {
            return false;
        }
        {
            if (\u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object).\u8d4b\u80fd, ((\u6241\u5e73\u5316)object).\u4e2d\u53f0, n) < 0) return false;
            return true;
        }
    }

    @Override
    public final void \u6c89\u6dc0(String string, String string2) {
        \u516c\u5173.\u8d4b\u80fd(null, string, string2);
    }

    @Override
    public final void \u6f0f\u6597(IBinder iBinder) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u516c\u5173.\u5e73\u53f0(iBinder));
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final List \u8d4b\u80fd(long l) {
        ArrayList<ActivityManager.RunningTaskInfo> arrayList;
        Object object;
        long l2 = l;
        int n = (int)((l2 & 0xFFFFFFFF00000000L) >>> 32);
        try {
            object = \u516c\u5173.\u8d4b\u80fd((int)(l2 & 0xFFFFFFFFL), true, n);
        }
        catch (Exception exception) {
            return Collections.EMPTY_LIST;
        }
        ArrayList<ActivityManager.RunningTaskInfo> arrayList2 = arrayList;
        arrayList = new ArrayList<ActivityManager.RunningTaskInfo>(((ArrayList)object).size());
        object = ((ArrayList)object).iterator();
        while (object.hasNext()) {
            arrayList2.add(\u516c\u5173.\u6293\u624b((Deque)object.next()));
        }
        return arrayList2;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final List \u8d4b\u80fd(long l, int n) {
        ArrayList<ActivityManager.RecentTaskInfo> arrayList;
        Object object;
        long l2 = l;
        int n2 = (int)((l2 & 0xFFFFFFFF00000000L) >>> 32);
        boolean bl = ((int)(l2 & 0xFFFFFFFFL) & 0x800000) != 0;
        try {
            object = \u516c\u5173.\u8d4b\u80fd(n, bl, n2);
        }
        catch (Exception exception) {
            return Collections.EMPTY_LIST;
        }
        ArrayList<ActivityManager.RecentTaskInfo> arrayList2 = arrayList;
        arrayList = new ArrayList<ActivityManager.RecentTaskInfo>(((ArrayList)object).size());
        object = ((ArrayList)object).iterator();
        while (object.hasNext()) {
            arrayList2.add(\u516c\u5173.\u8d4b\u80fd((Deque)object.next()));
        }
        return arrayList2;
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    @Override
    public final void \u8d4b\u80fd(IBinder var1_3, String var2_5, String var3_6, String var4_7, int var5_8) {
        block13: {
            this = \u9ad8\u5730.\u6293\u624b;
            {
                catch (Exception v0) {
                    return;
                }
            }
            // MONITOREXIT : this
            if (this.\u8d4b\u80fd.\u8d4b\u80fd(var5_8) != null) return;
            v1 = var1_3;
            v2 = var2_5;
            var6_9 = Binder.getCallingPid();
            \u8fb9\u754c.\u6293\u624b.getClass();
            var7_10 = \u8fb9\u754c.\u4e2d\u53f0.containsKey(var2_5);
            var8_11 = \u84dd\u6d77.\u8d4b\u80fd(v2, var7_10);
            var9_12 = v3;
            var9_12(var2_5, var3_6, var4_7, var7_10, var5_8, var8_11);
            var1_3.linkToDeath((IBinder.DeathRecipient)new \u9635\u5730(var1_3, var9_12), 0);
            this.\u8d4b\u80fd(var5_8, var9_12);
            v3.\u5e73\u53f0 = var6_9;
            \u9ad8\u5730.\u4e2d\u53f0.\u8d4b\u80fd(var6_9, var9_12);
            var0_1 = var3_6.hashCode();
            \u9ad8\u5730.\u95ed\u73af.\u8d4b\u80fd(var4_7.hashCode() + var0_1, var9_12);
            v3.\u54cd\u5e94.open();
            var0_2 = v1.queryLocalInterface("MundoAppThread");
            if (var0_2 == null) break block13;
            if (!(var0_2 instanceof \u6fc0\u6d3b)) break block13;
            var0_2 = (\u6fc0\u6d3b)var0_2;
            ** GOTO lbl38
        }
        var0_2 = v4;
        v4 = new \u52a9\u529b(var1_3);
lbl38:
        // 2 sources

        var9_12.\u7ed9\u5230 = var0_2;
        if (\u9ad8\u5730.\u6f0f\u6597 != var5_8) return;
        \u9ad8\u5730.\u6f0f\u6597 = 0;
        return;
        catch (Throwable var1_4) {
            // MONITOREXIT : this
            throw var1_4;
        }
    }

    @Override
    public final ComponentName \u8d4b\u80fd(IBinder iBinder) {
        block7: {
            block6: {
                Object object;
                block5: {
                    try {
                        object = (\u5fc3\u529b)((Object)\u4e2d\u53f0.get(iBinder));
                        if (object != null) break block5;
                        return null;
                    }
                    catch (Exception exception) {}
                }
                object = object.\u6293\u624b;
                if (object == null) break block6;
                object = (\u5fc3\u529b)((Object)object.get());
                if (object == null) break block6;
                return \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)object.\u8d4b\u80fd);
                break block7;
            }
            return null;
        }
        return null;
    }

    @Override
    public final String \u7ed9\u5230(IBinder iBinder) {
        block6: {
            block5: {
                Object object;
                try {
                    object = (\u5fc3\u529b)((Object)\u4e2d\u53f0.get(iBinder));
                    if (object == null) break block5;
                }
                catch (Exception exception) {
                    break block6;
                }
                object = object.\u6293\u624b;
                if (object == null) break block5;
                object = (\u5fc3\u529b)((Object)object.get());
                if (object == null) break block5;
                return object.\u4e2d\u53f0.\u8d4b\u80fd;
            }
            return null;
        }
        return null;
    }

    /*
     * Unable to fully structure code
     */
    @Override
    public final boolean \u6293\u624b(String var1_1, String var2_2) {
        block15: {
            block14: {
                this = \u84dd\u6d77.\u8d4b\u80fd(var1_1);
                if (this != null) break block14;
                return false;
            }
            v0 = this;
            var3_3 = v0.processName;
            try {
                v1 = \u9ad8\u5730.\u95ed\u73af;
                v2 = var2_2;
                var3_4 = var3_3.hashCode();
            }
            catch (Exception v3) {
                ** continue;
            }
            var3_4 = v2.hashCode() + var3_4;
            var4_5 = v1.\u8d4b\u80fd;
            if (\u753b\u997c.\u8d4b\u80fd(var4_5.\u8d4b\u80fd, var4_5.\u4e2d\u53f0, var3_4) < 0) break block15;
            v4 = true;
        }
lbl26:
        // 2 sources

        while (true) {
            v4 = false;
            break;
        }
        if (v4) {
            \u516c\u5173.\u8d4b\u80fd((ActivityInfo)this, var1_1, var2_2);
            return true;
        }
        try {
            v5 = var1_1;
            v6 = this;
        }
        catch (Exception v7) {}
        \u964d\u7ea7.\u8d4b\u80fd.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(java.lang.String android.content.pm.ActivityInfo java.lang.String ), ()V)((String)v5, (ActivityInfo)v6, (String)var2_2));
        return false;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u843d\u5730(String var1_1, String var2_2) {
        this = v0;
        try {
            v0 = new ArrayList<E>();
            var3_3 = CollectionsKt.iterator(\u516c\u5173.\u4e2d\u53f0.elements());
lbl5:
            // 4 sources

            while (var3_3.hasNext()) {
                var4_4 = (\u5fc3\u529b)var3_3.next();
                if (var1_1 != null && !Intrinsics.areEqual((Object)var4_4.\u4e2d\u53f0.\u8d4b\u80fd, (Object)var1_1)) continue;
                ** GOTO lbl-1000
            }
            ** GOTO lbl-1000
        }
        catch (Exception v1) {
            return;
        }
lbl-1000:
        // 1 sources

        {
            if (var2_2 != null && var2_2.length() != 0 && !Intrinsics.areEqual((Object)var2_2, (Object)var4_4.\u8d4b\u80fd.name)) ** GOTO lbl5
            this.add(var4_4);
        }
        ** GOTO lbl5
lbl-1000:
        // 1 sources

        {
            \u516c\u5173.\u8d4b\u80fd(this);
            return;
        }
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final boolean \u95ed\u73af(IBinder var1_1) {
        block10: {
            if (var1_1 == null) return false;
            this = (\u5fc3\u529b)\u516c\u5173.\u4e2d\u53f0.get(var1_1);
            if (this == null) {
                return false;
            }
            v0 = this;
            var1_1 = v1;
            v1 = new ArrayList<E>();
            var2_2 = v0.\u7ed9\u5230;
            if (var2_2 != null) break block10;
            return false;
        }
        try {
            var2_2 = var2_2.descendingIterator();
            while (var2_2.hasNext()) {
                var3_3 = (\u5fc3\u529b)var2_2.next();
                if (!var1_1.isEmpty()) ** break block11
                if (!Intrinsics.areEqual((Object)var3_3, (Object)this)) {
                    continue;
                }
                ** GOTO lbl27
            }
        }
        catch (Exception v2) {
            return true;
        }
        {
            if (!Intrinsics.areEqual((Object)\u516c\u5173.\u6293\u624b(var3_3.\u8d4b\u80fd), (Object)\u516c\u5173.\u6293\u624b(this.\u8d4b\u80fd))) break;
lbl27:
            // 2 sources

            var1_1.add(var3_3);
            continue;
        }
        \u516c\u5173.\u8d4b\u80fd((ArrayList)var1_1);
        return true;
    }

    @Override
    public final void \u4e2d\u53f0(String string) {
        if (string != null && string.length() != 0) {
            \u4f53\u7cfb.\u6293\u624b(string);
            return;
        }
    }

    @Override
    public final String \u8d4b\u80fd() {
        try {
            return String.valueOf(MNative.\u8d4b\u80fd(15704, null));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    @Override
    public final boolean \u4e2d\u53f0() {
        block3: {
            try {
                Object object = MNative.\u8d4b\u80fd(15699, null);
                if (object != null) break block3;
                return false;
            }
            catch (Throwable throwable) {
                return false;
            }
        }
        return Boolean.parseBoolean(object.toString());
    }

    @Override
    public final void \u8d4b\u80fd(String string) {
    }

    public static final ActivityInfo \u8d4b\u80fd(ComponentName componentName, PackageManager packageManager) {
        return packageManager.getActivityInfo(componentName, 512);
    }

    public static final List \u8d4b\u80fd(Intent intent, PackageManager packageManager) {
        return packageManager.queryIntentActivities(intent, 65536);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(\u54c1\u724c var0) {
        try {
            var0 = var0.\u8fed\u4ee3.iterator();
lbl3:
            // 2 sources

            while (true) {
                if (var0.hasNext() == false) return;
                var1_1 = (\u5fc3\u529b)var0.next();
                break;
            }
        }
        catch (Exception v0) {
            return;
        }
        {
            var2_2 = var1_1.\u6f0f\u6597;
            if (var2_2 == null) ** GOTO lbl-1000
        }
        {
            (\u5fc3\u529b)\u516c\u5173.\u4e2d\u53f0.remove(var2_2);
        }
lbl-1000:
        // 2 sources

        {
            v1 = var1_1;
            \u516c\u5173.\u6293\u624b.getClass();
        }
        {
            \u516c\u5173.\u8d4b\u80fd(v1);
            ** continue;
        }
    }

    public static final Unit \u5bf9\u6807(IBinder iBinder) {
        ActivityClient.getInstance().finishActivity(iBinder, 0, null, 0);
        return Unit.INSTANCE;
    }

    public static final Unit \u54cd\u5e94(IBinder iBinder) {
        ActivityTaskManager.getService().finishActivity(iBinder, 0, null, 0);
        return Unit.INSTANCE;
    }

    public static final Unit \u540c\u6b65(IBinder iBinder) {
        ((IActivityManager)\u8c03\u6027.\u8d4b\u80fd.get()).finishActivity(iBinder, 0, null, 0);
        return Unit.INSTANCE;
    }

    public static final Unit \u5bf9\u9f50(IBinder iBinder) {
        ((IActivityManager)\u8c03\u6027.\u8d4b\u80fd.get()).finishActivity(iBinder, 0, null, false);
        return Unit.INSTANCE;
    }

    public static final Serializable \u8d4b\u80fd(Serializable serializable) {
        return serializable;
    }

    public static final Object \u5e73\u53f0() {
        Object object;
        try {
            object = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)"373391dce5f0f6c5ba4bd107e59ede4f3e7f308e7fc8c7d4058ce1abf25fe963e81d81ef229c19da7db83b89fa28de1d"));
        }
        catch (Throwable throwable) {
            object = null;
        }
        object = (Serializable)object;
        if (object != null) {
            Object object2 = object;
            \u6c89\u6dc0 = () -> \u516c\u5173.\u8d4b\u80fd((Serializable)object2);
            return object2;
        }
        return new WeakReference<Object>(null);
    }

    public static final Serializable \u6293\u624b(Serializable serializable) {
        return serializable;
    }

    public static final Object \u5bf9\u9f50() {
        Object object;
        try {
            object = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)"373391dce5f0f6c5ba4bd107e59ede4fe12a5576f0099b4c82659dbf6c43a129bb1e7422a1be71f85b1cff92e0e59888b990af2116ae11846141f8a11ddc3a1e12871deb5421a8cac65cff0caf6d9832ec2e84d49dafa9dc7d05950f9e2bfb42"));
        }
        catch (Throwable throwable) {
            object = null;
        }
        object = (Serializable)object;
        if (object != null) {
            Object object2 = object;
            \u7ed9\u5230 = () -> \u516c\u5173.\u6293\u624b((Serializable)object2);
            return object2;
        }
        return new WeakReference<Object>(null);
    }

    public static final Class \u8d4b\u80fd(Class clazz) {
        return clazz;
    }

    public static final Class \u54cd\u5e94() {
        Object object;
        try {
            object = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)"1baa7e79d5ffd06c8f418924e9777c475cabffe9f04ce2ca2819c0b920422c4f0b558af304793ef9b11ef42457e7587c"));
        }
        catch (Throwable throwable) {
            object = null;
        }
        object = (Class)object;
        if (object != null) {
            Object object2 = object;
            \u5e73\u53f0 = () -> \u516c\u5173.\u8d4b\u80fd((Class)object2);
            return object2;
        }
        return IBinder.class;
    }

    public static final int \u8fed\u4ee3(IBinder iBinder) {
        return ActivityClient.getInstance().getTaskForActivity(iBinder, false);
    }

    public static final int \u4f18\u5316(IBinder iBinder) {
        return ActivityTaskManager.getService().getTaskForActivity(iBinder, false);
    }

    public static final int \u8ddf\u8fdb(IBinder iBinder) {
        return ((IActivityManager)\u8c03\u6027.\u8d4b\u80fd.get()).getTaskForActivity(iBinder, false);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6f0f\u6597(Intent intent, String object) {
        Context context;
        block15: {
            Object object2;
            block14: {
                Bundle bundle;
                Intent intent2;
                block13: {
                    Intent intent3;
                    try {
                        intent3 = intent;
                        \u6293\u624b.getClass();
                    }
                    catch (Exception exception) {
                        return;
                    }
                    object2 = \u516c\u5173.\u8d4b\u80fd(intent3);
                    if (object2 != null) break block13;
                    return;
                }
                context = \u98ce\u53e3.\u8d4b\u80fd;
                if (!((Boolean)object2.getSecond()).booleanValue()) break block14;
                Object object3 = object;
                object2 = (Class)\u5e73\u53f0.invoke();
                intent = (Intent)((Class)\u5e73\u53f0.invoke()).getConstructor(new Class[]{object2}).newInstance(intent);
                object2 = intent2;
                intent2 = new Intent(context, MundoIntermediary.class);
                Bundle bundle2 = bundle;
                new Bundle().putParcelable("android.intent.extra.INTENT", (Parcelable)intent);
                if (object3 != null) {
                    bundle2.putString(String.class.getName(), (String)object);
                }
                intent = object2.putExtras(bundle2);
            }
            Intent intent4 = intent;
            intent = null;
            intent = \u516c\u5173.\u8d4b\u80fd(intent4, (String)object, (IBinder)intent, (ActivityInfo)object2.getFirst());
            if (intent != null) break block15;
            return;
        }
        String string = "373391dce5f0f6c5ba4bd107e59ede4fe12a5576f0099b4c82659dbf6c43a129bb1e7422a1be71f85b1cff92e0e59888b990af2116ae11846141f8a11ddc3a1e3a852d114b9c7bac510b4969663cc1feec2e84d49dafa9dc7d05950f9e2bfb42";
        try {
            object = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)string));
        }
        catch (Throwable throwable) {
            object = null;
        }
        object = (Serializable)object;
        int n = object instanceof Number ? ((Number)object).intValue() : 0;
        context.startActivity(intent.addFlags(n));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(IBinder var0, IBinder var1_2) {
        try {
            v0 = var1_2 /* !! */ ;
            ((\u5fc3\u529b)var0).\u4e2d\u53f0.\u8fed\u4ee3.add(var0);
        }
        catch (Throwable v1) {
            return;
        }
        if (Intrinsics.areEqual((Object)(v0 != null), (Object)\u516c\u5173.\u6c89\u6dc0.invoke()) == false) return;
        ((\u5fc3\u529b)var0).\u6f0f\u6597 = var1_2 /* !! */ ;
        var2_3 = \u516c\u5173.\u4e2d\u53f0;
        if (var1_2 /* !! */  == null) {
            return;
        }
        v2 = var0;
        var2_3.put(var1_2 /* !! */ , var0);
        var2_4 = ((\u5fc3\u529b)v2).\u6c89\u6dc0;
        if (var2_4 != -1) ** GOTO lbl-1000
        var2_5 = (\u5fc3\u529b)var0;
        var1_2 /* !! */  = \u516c\u5173.\u54cd\u5e94.invoke((Object)var1_2 /* !! */ );
        var3_7 = ((Number)var1_2 /* !! */ ).intValue();
        var2_5.\u6c89\u6dc0 = ((Number)var1_2 /* !! */ ).intValue();
        if (var3_7 == -1) {
            return;
        }
        var2_4 = var3_7;
lbl-1000:
        // 2 sources

        {
            var1_2 /* !! */  = \u516c\u5173.\u95ed\u73af;
        }
        {
            var3_8 = \u8bae\u7a0b.\u8d4b\u80fd;
            ** synchronized (var1_2 /* !! */ )
        }
lbl-1000:
        // 1 sources

        {
            var4_10 = var1_2 /* !! */ .\u8d4b\u80fd;
            {
                block25: {
                    catch (Throwable var0_1) {
                        throw var0_1;
                    }
                    {
                        var5_11 = var4_10.\u8d4b\u80fd;
                    }
                    {
                        var6_13 = var4_10.\u4e2d\u53f0;
                    }
                    {
                        var7_15 = \u753b\u997c.\u8d4b\u80fd(var4_10.\u8d4b\u80fd, var6_13, var2_4);
                        if (var7_15 < 0) break block25;
                    }
                    {
                        var2_6 = var4_10.\u6293\u624b[var7_15];
                        ** GOTO lbl70
                    }
                }
                var5_12 = ~var7_15;
                {
                    var4_10.\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(var5_11, var6_13, var5_12, var2_4);
                    var2_4 = var6_13 + 1;
                }
                {
                    var4_10.\u4e2d\u53f0 = var2_4;
                    var2_6 = var3_8.invoke();
                    var3_8 = var4_10.\u6293\u624b;
                }
                {
                    if (var2_4 > var4_10.\u6293\u624b.length) ** GOTO lbl58
                    v3 = var6_13;
                    var6_13 = var5_12 + 1;
                }
                var7_15 = v3 - var5_12;
                {
                    System.arraycopy(var3_8, var5_12, var3_8, var6_13, var7_15);
                    var3_8[var5_12] = var2_6;
                    ** GOTO lbl69
lbl58:
                    // 1 sources

                    v4 = var3_8;
                    v5 = var5_12;
                    v6 = var3_8;
                    v7 = new Object[(var6_13 | 1) << 1];
                }
                var6_14 = v7;
                {
                    System.arraycopy(var3_8, 0, var6_14, 0, var5_12);
                    v7[var5_12] = var2_6;
                    var3_9 = var5_12 + 1;
                    var5_12 = v6.length - var5_12;
                }
                {
                    System.arraycopy(v4, v5, var6_14, var3_9, var5_12);
                    var3_8 = var6_14;
lbl69:
                    // 2 sources

                    var4_10.\u6293\u624b = var3_8;
lbl70:
                    // 2 sources

                    // MONITOREXIT @DISABLED, blocks:[18, 19, 20] lbl70 : MonitorExitStatement: MONITOREXIT : var1_2 /* !! */ 
                    var1_2 /* !! */  = (Deque)var2_6;
                    ((\u5fc3\u529b)var0).\u7ed9\u5230 = var1_2 /* !! */ ;
                    ((Deque)var2_6).addLast(var0);
                }
                return;
            }
        }
    }

    public static final void \u540c\u6b65() {
        try {}
        catch (Exception exception) {
            return;
        }
        Toast.makeText((Context)\u98ce\u53e3.\u8d4b\u80fd, (CharSequence)"SDK a\u00fan no est\u00e1 bien preparado, por favor espere hasta que est\u00e9 bien preparado. Puede ponerse en contacto con nuestro servicio de atenci\u00f3n al cliente para obtener m\u00e1s informaci\u00f3n. Correo electr\u00f3nico: help@62v.net", (int)1).show();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(ActivityInfo activityInfo, String object, String object2) {
        GenericDeclaration genericDeclaration;
        block12: {
            ActivityInfo activityInfo2;
            try {
                if (!\u4f53\u7cfb.\u8d4b\u80fd()) {
                    if (!\u62bd\u8c61.\u6f0f\u6597) return;
                    \u98ce\u53e3.\u8d4b\u80fd.getMainExecutor().execute(\u516c\u5173::\u540c\u6b65);
                    return;
                }
                activityInfo2 = activityInfo;
                \u6293\u624b.getClass();
            }
            catch (Exception exception) {
                return;
            }
            genericDeclaration = (Class)\u5e73\u53f0.invoke();
            if (activityInfo2 != null || (activityInfo = \u84dd\u6d77.\u8d4b\u80fd((String)object)) != null) break block12;
            return;
        }
        Object object3 = object;
        ActivityInfo activityInfo3 = activityInfo;
        object = \u9ad8\u5730.\u6293\u624b((String)object3, activityInfo3.processName, (String)object2);
        if (object == null) {
            return;
        }
        Class clazz = genericDeclaration;
        object2 = null;
        genericDeclaration = clazz.getConstructor(new Class[]{genericDeclaration});
        Serializable serializable = (Serializable)\u4f53\u7cfb.\u95ed\u73af("dacb40af3f1463c984db5b78e49e09a53c32aaf0570cd46d212a92b177a3c1dc1586e41ecd7bfeb32099a12c48360e3b");
        serializable = ((Intent)clazz.getConstructor(String.class).newInstance(serializable)).addCategory(String.valueOf(\u4f53\u7cfb.\u8d4b\u80fd("f465b9d6d25f5238da6efb65fd9d5f27d32ed715de3aac23c3b519979485ee7c55ba36ed1bba1787a4ba8fee66f24b02")));
        Serializable serializable2 = (Serializable)\u4f53\u7cfb.\u95ed\u73af("373391dce5f0f6c5ba4bd107e59ede4fe12a5576f0099b4c82659dbf6c43a129bb1e7422a1be71f85b1cff92e0e59888b990af2116ae11846141f8a11ddc3a1e2c771955eea519fcfcfb497018d12287ec2e84d49dafa9dc7d05950f9e2bfb42");
        int n = serializable2 instanceof Number ? ((Number)serializable2).intValue() : 0;
        Object object4 = object2;
        object2 = serializable.addFlags(n);
        activityInfo = \u516c\u5173.\u8d4b\u80fd((IBinder)object4, (Intent)((Constructor)genericDeclaration).newInstance(object2), (\u54c1\u724c)object, activityInfo, false);
        if (activityInfo == null) return;
        if (!((\u54c1\u724c)object).\u6c89\u6dc0) return;
        object = \u98ce\u53e3.\u8d4b\u80fd;
        object2 = (Serializable)\u4f53\u7cfb.\u95ed\u73af("373391dce5f0f6c5ba4bd107e59ede4fe12a5576f0099b4c82659dbf6c43a129bb1e7422a1be71f85b1cff92e0e59888b990af2116ae11846141f8a11ddc3a1e3a852d114b9c7bac510b4969663cc1feec2e84d49dafa9dc7d05950f9e2bfb42");
        int n2 = object2 instanceof Number ? ((Number)object2).intValue() : 0;
        object.startActivity(activityInfo.addFlags(n2));
    }

    public static final void \u5e73\u53f0(IBinder object) {
        block5: {
            try {
                object = (\u5fc3\u529b)((Object)\u4e2d\u53f0.remove(object));
                if (object == null) break block5;
            }
            catch (Exception exception) {}
            Object object2 = object;
            Object object3 = object2;
            object2.\u4e2d\u53f0.\u8fed\u4ee3.remove(object);
            \u6293\u624b.getClass();
            \u516c\u5173.\u8d4b\u80fd((\u5fc3\u529b)((Object)object3));
            return;
        }
    }

    public static final void \u8d4b\u80fd(String string, ActivityInfo activityInfo, String string2) {
        ActivityInfo activityInfo2;
        String string3;
        try {
            string3 = string;
            activityInfo2 = activityInfo;
        }
        catch (Exception exception) {
            return;
        }
        \u9ad8\u5730.\u8d4b\u80fd(string3, activityInfo2.processName, string2);
    }

    static {
        boolean bl = \u62bd\u8c61.\u5e73\u53f0;
        \u6f0f\u6597 = bl ? \u516c\u5173::\u5bf9\u6807 : (\u62bd\u8c61.\u6c89\u6dc0 ? \u516c\u5173::\u54cd\u5e94 : (\u62bd\u8c61.\u4e2d\u53f0 ? \u516c\u5173::\u540c\u6b65 : \u516c\u5173::\u5bf9\u9f50));
        \u6c89\u6dc0 = \u516c\u5173::\u5e73\u53f0;
        \u7ed9\u5230 = \u516c\u5173::\u5bf9\u9f50;
        \u5e73\u53f0 = \u516c\u5173::\u54cd\u5e94;
        \u54cd\u5e94 = bl ? \u516c\u5173::\u8fed\u4ee3 : (\u62bd\u8c61.\u6c89\u6dc0 ? \u516c\u5173::\u4f18\u5316 : \u516c\u5173::\u8ddf\u8fdb);
    }

    /*
     * Enabled aggressive block sorting
     */
    public static Pair \u6293\u624b(List list) {
        boolean bl;
        List list2 = list;
        ResolveInfo resolveInfo = (ResolveInfo)list2.get(0);
        ActivityInfo activityInfo = resolveInfo.activityInfo;
        if (list2.size() != 1) {
            list = (ResolveInfo)list.get(1);
            if (resolveInfo.priority == ((ResolveInfo)list).priority && resolveInfo.isDefault == ((ResolveInfo)list).isDefault) {
                bl = true;
                return TuplesKt.to((Object)activityInfo, (Object)bl);
            }
        }
        bl = false;
        return TuplesKt.to((Object)activityInfo, (Object)bl);
    }

    /*
     * Exception decompiling
     */
    public static Pair \u8d4b\u80fd(Intent var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 8[TRYBLOCK] [8 : 98->106)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static void \u8d4b\u80fd(\u5fc3\u529b \u5fc3\u529b2) {
        Object object = \u5fc3\u529b2.\u7ed9\u5230;
        if (object != null && object.removeLastOccurrence((Object)\u5fc3\u529b2) && object.isEmpty()) {
            object = \u95ed\u73af;
            int n = \u5fc3\u529b2.\u6c89\u6dc0;
            synchronized (object) {
                ((\u78b0\u4e00\u4e0b)object).\u8d4b\u80fd.\u6293\u624b(n);
                return;
            }
        }
    }

    public static String \u6293\u624b(ActivityInfo activityInfo) {
        int n = activityInfo.launchMode;
        if (n != 3 && n != 4) {
            String string = activityInfo.taskAffinity;
            if (string == null) {
                string = activityInfo.applicationInfo.taskAffinity;
                if (string == null) {
                    return activityInfo.packageName;
                }
                return string;
            }
            return string;
        }
        return activityInfo.name;
    }

    public static boolean \u8d4b\u80fd(ActivityInfo activityInfo) {
        int n = activityInfo.launchMode;
        return Intrinsics.areEqual((Object)(2 <= n && n < 5 ? 1 : 0), (Object)\u6c89\u6dc0.invoke());
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(ArrayList iterator) {
        try {
            iterator = ((ArrayList)((Object)iterator)).iterator();
        }
        catch (Throwable throwable) {}
        return;
        while (iterator.hasNext()) {
            \u6f0f\u6597.invoke((Object)((\u5fc3\u529b)((Object)iterator.next())).\u6f0f\u6597);
        }
    }

    /*
     * Exception decompiling
     */
    public static Intent \u8d4b\u80fd(IBinder var0, Intent var1_4, \u54c1\u724c var2_6, ActivityInfo var3_12, boolean var4_14) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 1[TRYBLOCK] [1 : 24->27)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static Intent \u8d4b\u80fd(IBinder object, Intent intent, \u54c1\u724c \u54c1\u724c2, boolean bl) {
        Pair pair;
        block8: {
            Bundle bundle;
            Intent intent2;
            try {
                pair = \u516c\u5173.\u8d4b\u80fd(intent);
                if (pair == null) {
                    return null;
                }
                if (!((Boolean)pair.getSecond()).booleanValue()) break block8;
                object = \u54c1\u724c2.\u4e2d\u53f0;
            }
            catch (Exception exception) {
                return null;
            }
            \u54c1\u724c2 = intent2;
            intent2 = new Intent(\u98ce\u53e3.\u8d4b\u80fd, MundoIntermediary.class);
            Bundle bundle2 = bundle;
            new Bundle().putParcelable("android.intent.extra.INTENT", (Parcelable)intent);
            if (object == null) return \u54c1\u724c2.putExtras(bundle2);
            bundle2.putString(String.class.getName(), (String)object);
            return \u54c1\u724c2.putExtras(bundle2);
        }
        return \u516c\u5173.\u8d4b\u80fd(object, intent, \u54c1\u724c2, (ActivityInfo)pair.getFirst(), bl);
    }

    /*
     * Exception decompiling
     */
    public static ArrayList \u8d4b\u80fd(int var0, boolean var1_3, int var2_4) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 13[TRYBLOCK] [13 : 172->179)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static ActivityManager.RunningTaskInfo \u6293\u624b(Deque object) {
        ActivityManager.RunningTaskInfo runningTaskInfo;
        ActivityManager.RunningTaskInfo runningTaskInfo2 = runningTaskInfo;
        Deque deque = object;
        ActivityManager.RunningTaskInfo runningTaskInfo3 = runningTaskInfo2;
        runningTaskInfo2();
        object = (\u5fc3\u529b)((Object)object.peekFirst());
        runningTaskInfo3.id = ((\u5fc3\u529b)((Object)object)).\u6c89\u6dc0;
        runningTaskInfo3.baseActivity = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)((\u5fc3\u529b)((Object)object)).\u8d4b\u80fd);
        runningTaskInfo.topActivity = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)((\u5fc3\u529b)((Object)deque.peekLast())).\u8d4b\u80fd);
        runningTaskInfo.numActivities = 1;
        if (\u62bd\u8c61.\u6c89\u6dc0) {
            ActivityManager.RunningTaskInfo runningTaskInfo4 = runningTaskInfo2;
            runningTaskInfo2.taskId = ((\u5fc3\u529b)((Object)object)).\u6c89\u6dc0;
            runningTaskInfo4.baseIntent = ((\u5fc3\u529b)((Object)object)).\u95ed\u73af;
            runningTaskInfo4.isRunning = true;
            if (\u62bd\u8c61.\u7ed9\u5230) {
                \u4e0d\u53ef\u63a7.\u6293\u624b.\u8d4b\u80fd((Object)runningTaskInfo2, \u4e0d\u53ef\u63a7.\u8d4b\u80fd.invoke());
                if (\u62bd\u8c61.\u5e73\u53f0) {
                    \u4e0d\u53ef\u63a7.\u4e2d\u53f0.\u8d4b\u80fd((Object)runningTaskInfo2, (Object)Boolean.TRUE);
                    return runningTaskInfo2;
                }
            }
        }
        return runningTaskInfo2;
    }

    public static ActivityManager.RecentTaskInfo \u8d4b\u80fd(Deque deque) {
        int n;
        ActivityManager.RecentTaskInfo recentTaskInfo;
        ActivityManager.RecentTaskInfo recentTaskInfo2 = recentTaskInfo;
        recentTaskInfo2();
        \u5fc3\u529b \u5fc3\u529b2 = (\u5fc3\u529b)((Object)deque.peekFirst());
        recentTaskInfo.id = n = \u5fc3\u529b2.\u6c89\u6dc0;
        recentTaskInfo.persistentId = n;
        recentTaskInfo.affiliatedTaskId = n;
        recentTaskInfo.baseIntent = \u5fc3\u529b2.\u95ed\u73af;
        if (\u62bd\u8c61.\u6293\u624b) {
            recentTaskInfo2.numActivities = 1;
            recentTaskInfo2.baseActivity = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)\u5fc3\u529b2.\u8d4b\u80fd);
            recentTaskInfo2.topActivity = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)((\u5fc3\u529b)((Object)deque.peekLast())).\u8d4b\u80fd);
            if (\u62bd\u8c61.\u6c89\u6dc0) {
                recentTaskInfo2.isRunning = true;
                if (\u62bd\u8c61.\u7ed9\u5230) {
                    \u4e0d\u53ef\u63a7.\u6293\u624b.\u8d4b\u80fd((Object)recentTaskInfo2, \u4e0d\u53ef\u63a7.\u8d4b\u80fd.invoke());
                    if (\u62bd\u8c61.\u5e73\u53f0) {
                        \u4e0d\u53ef\u63a7.\u4e2d\u53f0.\u8d4b\u80fd((Object)recentTaskInfo2, (Object)Boolean.TRUE);
                        return recentTaskInfo2;
                    }
                }
            }
        }
        return recentTaskInfo2;
    }

    public static void \u8d4b\u80fd(\u54c1\u724c \u54c1\u724c2) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u516c\u5173.\u6293\u624b(\u54c1\u724c2));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static Intent \u8d4b\u80fd(Intent intent, String object, IBinder iBinder, ActivityInfo activityInfo) {
        Object object2;
        block17: {
            String string;
            Object object3;
            block16: {
                try {
                    object3 = MNative.\u8d4b\u80fd(15699, null);
                    if (object3 != null) break block16;
                    return null;
                }
                catch (Throwable throwable) {
                    return null;
                }
            }
            boolean bl = Boolean.parseBoolean(object3.toString());
            if (!bl) {
                return null;
            }
            try {
                string = "05da480a2e6b96101e23154016c6de50aa37a1fa9cf19c2866a1b796eb1e51af1faff776a7eaa0abfc9d7fe3ac3ab3c3d6c16ac3983b2c0178773527e23e00c1";
            }
            catch (Exception exception) {
                return null;
            }
            try {
                object2 = MNative.\u8d4b\u80fd(15706, (Serializable)((Object)string));
            }
            catch (Throwable throwable) {
                object2 = null;
            }
            object2 = (Class)object2;
            if (object2 == null) return null;
            activityInfo = (ActivityInfo)((Class)object2).getConstructor(new Class[]{object2}).newInstance(activityInfo);
            if (activityInfo == null) return null;
            ActivityInfo activityInfo2 = activityInfo;
            object = \u9ad8\u5730.\u6293\u624b(activityInfo2.packageName, activityInfo.processName, (String)object);
            if (object != null) break block17;
            return null;
        }
        object2 = (Class)\u5e73\u53f0.invoke();
        Constructor constructor = ((Class)object2).getConstructor(new Class[]{object2});
        intent = \u516c\u5173.\u8d4b\u80fd(iBinder, intent, (\u54c1\u724c)object, activityInfo, false);
        return (Intent)constructor.newInstance(intent);
    }

    public static void \u8d4b\u80fd(ActivityInfo activityInfo, String string, String string2) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u516c\u5173.\u6293\u624b(activityInfo, string, string2));
    }
}

