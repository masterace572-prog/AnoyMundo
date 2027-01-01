/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.IServiceConnection
 *  android.app.IServiceConnection$Stub
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.Intent$FilterComparison
 *  android.content.IntentFilter
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.ProviderInfo
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  android.os.Binder
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Process
 *  kotlin.Pair
 *  kotlin.Result
 *  kotlin.ResultKt
 *  kotlin.Unit
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.functions.Function3
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import java.lang.invoke.LambdaMetafactory;
import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u53d8\u9769;
import top.bienvenido.date_24323.\u54c1\u724c;
import top.bienvenido.date_24323.\u5bf9\u4e00\u4e0b;
import top.bienvenido.date_24323.\u5c01\u88c5;
import top.bienvenido.date_24323.\u611f\u6069;
import top.bienvenido.date_24323.\u6218\u5f79;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6fc0\u6d3b;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u78b0\u4e00\u4e0b;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.date_24323.\u9ad8\u5730;
import top.bienvenido.date_24323.\u9ad8\u7a7a;

public final class \u5408\u529b
extends \u611f\u6069 {
    public static final \u5408\u529b \u6293\u624b;
    public static final ConcurrentHashMap \u4e2d\u53f0;
    public static final Function3 \u95ed\u73af;
    public static final \u6218\u5f79 \u843d\u5730;
    public static final ConcurrentHashMap \u6f0f\u6597;

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u8d4b\u80fd(\u54c1\u724c \u54c1\u724c2) {
        IBinder[] iBinderArray;
        try {
            iBinderArray = ((AbstractCollection)\u54c1\u724c2.\u540c\u6b65).iterator();
            while (iBinderArray.hasNext()) {
                \u4e2d\u53f0.remove((IBinder)iBinderArray.next());
            }
        }
        catch (Exception exception) {
            return;
        }
        {
            iBinderArray = \u54c1\u724c2.\u5bf9\u6807.toArray(new IBinder[0]);
        }
        {
            ((AbstractCollection)\u54c1\u724c2.\u5bf9\u6807).clear();
            int n = 0;
            int n2 = iBinderArray.length;
            while (n < n2) {
                this.\u6293\u624b(iBinderArray[n]);
                ++n;
            }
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
    public final IBinder \u8d4b\u80fd(String var1_2, String var2_3, ProviderInfo[] var3_4, String[] var4_5, int var5_6) {
        block18: {
            block17: {
                try {
                    this = \u8fb9\u754c.\u6293\u624b.\u7ed9\u5230(var1_2);
                    if (this != null) break block17;
                    v0 = var1_2;
                }
                catch (Exception v1) {
                    return null;
                }
                this = (ProviderInfo)\u98ce\u53e3.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(java.lang.String android.content.pm.PackageManager ), (Landroid/content/pm/PackageManager;)Landroid/content/pm/ProviderInfo;)((String)v0));
                if (this == null) return null;
                if (\u8fb9\u754c.\u95ed\u73af.containsKey(this.packageName) == false) return null;
                if (this == null) {
                    return null;
                }
            }
            var6_8 = \u9ad8\u5730.\u6293\u624b;
            ** synchronized (var6_8)
lbl-1000:
            // 1 sources

            {
                v2 = var6_8.\u8d4b\u80fd.\u8d4b\u80fd(var5_6);
            }
            var5_7 = (\u54c1\u724c)v2;
            if (var5_7 == null) ** GOTO lbl29
            if (Intrinsics.areEqual((Object)var5_7.\u8d4b\u80fd, (Object)this.packageName) && (Intrinsics.areEqual((Object)var5_7.\u6293\u624b, (Object)this.processName) || this.multiprocess)) {
                var3_4[0] = this;
                return null;
            }
lbl29:
            // 3 sources

            if ((this = \u9ad8\u5730.\u6293\u624b(this.packageName, this.processName, (String)var2_3)) != null) break block18;
            return null;
        }
        var2_3 = this.\u7ed9\u5230;
        if (var2_3 == null) return null;
        var1_2 = var2_3.\u5bf9\u9f50(var1_2);
        if (var1_2 == null) return null;
        var4_5[0] = \u98ce\u53e3.\u6293\u624b + ".provider.stub" + this.\u843d\u5730;
        return var1_2;
        {
            catch (Throwable var0_1) {
                throw var0_1;
            }
        }
    }

    @Override
    public final ComponentName \u843d\u5730(Intent intent, String object) {
        block7: {
            block6: {
                try {
                    \u5408\u529b \u5408\u529b2 = \u5408\u529b.\u8d4b\u80fd(intent);
                    if (\u5408\u529b2 != null) break block6;
                    return null;
                }
                catch (Exception exception) {
                    return null;
                }
            }
            \u5408\u529b \u5408\u529b3 = \u5408\u529b2;
            object = \u9ad8\u5730.\u6293\u624b(((ServiceInfo)\u5408\u529b3).packageName, ((ServiceInfo)\u5408\u529b2).processName, (String)object);
            if (object != null) break block7;
            return null;
        }
        \u5408\u529b \u5408\u529b4 = \u5408\u529b2;
        Object object2 = object;
        \u5408\u529b \u5408\u529b5 = \u5408\u529b2;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u8d4b\u80fd((\u54c1\u724c)object2, (ServiceInfo)\u5408\u529b5, intent));
        return \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)\u5408\u529b4);
    }

    @Override
    public final int \u4e2d\u53f0(Intent object, String object2) {
        block11: {
            block10: {
                block9: {
                    block8: {
                        try {
                            \u5408\u529b \u5408\u529b2 = \u5408\u529b.\u8d4b\u80fd(object);
                            if (\u5408\u529b2 != null) break block8;
                            return -1;
                        }
                        catch (Exception exception) {
                            return -1;
                        }
                    }
                    \u5408\u529b \u5408\u529b3 = \u5408\u529b2;
                    object = \u9ad8\u5730.\u8d4b\u80fd(((ServiceInfo)\u5408\u529b3).processName, object2);
                    if (object != null) break block9;
                    return 0;
                }
                object2 = (\u53d8\u9769)((Object)object.\u5bf9\u9f50.\u8d4b\u80fd(((ServiceInfo)\u5408\u529b2).name.hashCode()));
                if (object2 != null) break block10;
                return 0;
            }
            ((\u53d8\u9769)((Object)object2)).\u95ed\u73af = 0;
            if (((\u53d8\u9769)((Object)object2)).\u6f0f\u6597.isEmpty()) break block11;
            return 0;
        }
        Object object3 = object;
        Object object4 = object2;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u8d4b\u80fd((\u54c1\u724c)object3, (\u53d8\u9769)((Object)object4), (ServiceInfo)\u5408\u529b2));
        return 1;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final boolean \u8d4b\u80fd(ComponentName componentName, IBinder iBinder, int n) {
        IBinder iBinder2;
        try {
            if (!(iBinder instanceof \u53d8\u9769)) {
                return false;
            }
            if (componentName != null && !Intrinsics.areEqual((Object)componentName.getClassName(), (Object)((\u53d8\u9769)iBinder).\u6293\u624b.name)) {
                return true;
            }
        }
        catch (Exception exception) {
            return false;
        }
        {
            if (n >= 0 && ((\u53d8\u9769)iBinder).\u95ed\u73af != n) {
                return true;
            }
            if (!((\u53d8\u9769)iBinder).\u6f0f\u6597.isEmpty()) {
                return true;
            }
            iBinder2 = iBinder;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u5e73\u53f0(iBinder2));
            return true;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final int \u6293\u624b(Intent var1_1, IBinder var2_2, String var3_3) {
        try {
            this = \u5408\u529b.\u8d4b\u80fd(var1_1);
            if (this == null) {
                return -1;
            }
        }
        catch (Exception v0) {
            return -1;
        }
        {
            v1 = this;
        }
        {
            var3_3 = \u9ad8\u5730.\u6293\u624b(v1.packageName, this.processName, (String)var3_3);
            if (var3_3 != null) ** GOTO lbl-1000
            return 0;
        }
lbl-1000:
        // 1 sources

        {
            var4_4 = (\u53d8\u9769)var3_3.\u5bf9\u9f50.\u8d4b\u80fd(this.name.hashCode());
            if (var4_4 != null) ** GOTO lbl-1000
        }
        {
            v2 = var3_3;
            v3 = v2;
            v4 = v2;
        }
        var4_4 = v5;
        {
            v5 = new \u53d8\u9769((\u54c1\u724c)var3_3, (ServiceInfo)this);
            v3.\u5bf9\u9f50.\u8d4b\u80fd(this.name.hashCode(), (Object)var4_4);
            var5_5 = v4.\u7ed9\u5230;
            if (var5_5 == null) ** GOTO lbl-1000
        }
        {
            var5_5.\u8d4b\u80fd(this.name, null, (IBinder)var4_4, 0);
        }
lbl-1000:
        // 3 sources

        {
            if ((this = \u5408\u529b.\u4e2d\u53f0).containsKey(var2_2)) ** GOTO lbl-1000
            var5_6 = var4_4.\u6f0f\u6597.size();
            if (var5_6 <= 3000) ** GOTO lbl-1000
            return 0;
        }
lbl-1000:
        // 1 sources

        {
            v6 = var5_6;
            v7 = this;
            v8 = var2_2;
            v9 = var4_4;
            var3_3.\u540c\u6b65.add(var2_2);
        }
        {
            v9.\u6f0f\u6597.add(var2_2);
        }
        {
            v7.put(v8, var4_4);
        }
        if (v6 <= 500) ** GOTO lbl-1000
        {
            v10 = var4_4;
            v11 = var3_3;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(top.bienvenido.date_24323.\u53d8\u9769 top.bienvenido.date_24323.\u54c1\u724c android.os.IBinder ), ()V)((\u53d8\u9769)v10, (\u54c1\u724c)v11, (IBinder)var2_2));
        }
lbl-1000:
        // 3 sources

        {
            if ((this = var4_4.\u4e2d\u53f0) == null || !((Intent)this.getFirst()).filterEquals(var1_1)) ** GOTO lbl49
            v12 = var2_2;
            v13 = var4_4;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(android.os.IBinder top.bienvenido.date_24323.\u53d8\u9769 kotlin.Pair ), ()V)((IBinder)v12, (\u53d8\u9769)v13, (Pair)this));
            return 1;
lbl49:
            // 1 sources

            v14 = var4_4;
            v15 = var1_1;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(top.bienvenido.date_24323.\u53d8\u9769 android.content.Intent android.os.IBinder top.bienvenido.date_24323.\u54c1\u724c ), ()V)((\u53d8\u9769)v14, (Intent)v15, (IBinder)var2_2, (\u54c1\u724c)var3_3));
            return 1;
        }
    }

    @Override
    public final boolean \u4e2d\u53f0(IBinder iBinder) {
        block4: {
            try {
                Binder binder = (\u53d8\u9769)((Object)\u4e2d\u53f0.remove(iBinder));
                if (binder != null) break block4;
                return false;
            }
            catch (Exception exception) {
                return false;
            }
        }
        Binder binder = binder;
        IBinder iBinder2 = iBinder;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u8d4b\u80fd((\u53d8\u9769)binder, iBinder2));
        return true;
    }

    @Override
    public final boolean \u8d4b\u80fd(IBinder iBinder, Intent intent, IBinder iBinder2) {
        block6: {
            block5: {
                try {
                    if (iBinder instanceof \u53d8\u9769) break block5;
                    return false;
                }
                catch (Throwable throwable) {
                    return false;
                }
            }
            \u5408\u529b \u5408\u529b2 = (IBinder)((\u53d8\u9769)iBinder).\u843d\u5730.remove(new Intent.FilterComparison(intent));
            if (\u5408\u529b2 != null) break block6;
            return false;
        }
        IBinder iBinder3 = iBinder;
        Intent intent2 = intent;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u8d4b\u80fd(iBinder3, intent2, iBinder2, (IBinder)\u5408\u529b2));
        return true;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final IBinder \u8d4b\u80fd(ComponentName object, String string) {
        block9: {
            block8: {
                Object object2;
                try {
                    object2 = object;
                    \u8fb9\u754c.\u6293\u624b.getClass();
                }
                catch (Exception exception) {
                    return null;
                }
                \u5408\u529b \u5408\u529b2 = (ServiceInfo)\u8fb9\u754c.\u6f0f\u6597(object2);
                if (\u5408\u529b2 != null) break block8;
                Object object3 = object;
                \u5408\u529b2 = (ServiceInfo)\u98ce\u53e3.\u8d4b\u80fd(arg_0 -> \u5408\u529b.\u8d4b\u80fd((ComponentName)object3, arg_0));
                if (\u5408\u529b2 != null) break block8;
                return null;
            }
            \u5408\u529b \u5408\u529b3 = \u5408\u529b2;
            object = \u9ad8\u5730.\u8d4b\u80fd(((ServiceInfo)\u5408\u529b3).processName, string);
            if (object != null) break block9;
            return null;
        }
        return (IBinder)object.\u5bf9\u9f50.\u8d4b\u80fd(((ServiceInfo)\u5408\u529b2).name.hashCode());
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    @Override
    public final String[] \u95ed\u73af(int n) {
        String[] stringArray = new String[3];
        for (int i = 0; i < 3; ++i) {
            stringArray[i] = "";
        }
        Object object = \u9ad8\u5730.\u4e2d\u53f0;
        {
            catch (Exception exception) {
                return stringArray;
            }
        }
        Object object2 = ((\u78b0\u4e00\u4e0b)object).\u8d4b\u80fd.\u8d4b\u80fd(n);
        // MONITOREXIT : object
        object = (\u54c1\u724c)object2;
        if (object == null) return stringArray;
        int n2 = 0;
        stringArray[n2] = ((\u54c1\u724c)object).\u8d4b\u80fd;
        n2 = 1;
        stringArray[n2] = ((\u54c1\u724c)object).\u6293\u624b;
        n2 = 2;
        stringArray[n2] = ((\u54c1\u724c)object).\u4e2d\u53f0;
        return stringArray;
        catch (Throwable throwable) {
            // MONITOREXIT : object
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
    @Override
    public final void \u8d4b\u80fd(int n, IBinder iBinder, IntentFilter intentFilter) {
        \u5c01\u88c5 \u5c01\u88c52;
        \u5bf9\u4e00\u4e0b \u5bf9\u4e00\u4e0b2;
        Object object;
        block18: {
            \u5bf9\u4e00\u4e0b \u5bf9\u4e00\u4e0b3;
            block17: {
                Object object2;
                try {
                    object2 = \u9ad8\u5730.\u6293\u624b;
                }
                catch (Exception exception) {
                    return;
                }
                Object object3 = ((\u78b0\u4e00\u4e0b)object2).\u8d4b\u80fd.\u8d4b\u80fd(n);
                // MONITOREXIT : object2
                object2 = (\u54c1\u724c)object3;
                if (object2 != null) break block17;
                return;
            }
            if (((AbstractCollection)((\u54c1\u724c)object2).\u5bf9\u6807).size() >= 100) {
                return;
            }
            object = \u6f0f\u6597;
            \u5bf9\u4e00\u4e0b2 = (\u5bf9\u4e00\u4e0b)object.get(iBinder);
            if (\u5bf9\u4e00\u4e0b2 != null) break block18;
            Object object4 = object2;
            ConcurrentHashMap concurrentHashMap = object;
            IBinder iBinder2 = iBinder;
            \u5bf9\u4e00\u4e0b2 = \u5bf9\u4e00\u4e0b3;
            \u5bf9\u4e00\u4e0b3 = new \u5bf9\u4e00\u4e0b(iBinder, (\u54c1\u724c)object2);
            concurrentHashMap.put(iBinder2, \u5bf9\u4e00\u4e0b2);
            ((\u54c1\u724c)object4).\u5bf9\u6807.add(iBinder);
        }
        if (\u5bf9\u4e00\u4e0b2.\u8d4b\u80fd(intentFilter)) {
            return;
        }
        \u5bf9\u4e00\u4e0b \u5bf9\u4e00\u4e0b4 = \u5bf9\u4e00\u4e0b2;
        object = \u5c01\u88c52;
        \u5bf9\u4e00\u4e0b4.add(new \u5c01\u88c5(intentFilter, \u5bf9\u4e00\u4e0b2, ((\u54c1\u724c)object2).\u8d4b\u80fd));
        \u843d\u5730.\u8d4b\u80fd((IntentFilter)object);
        return;
        catch (Throwable throwable) {
            // MONITOREXIT : object2
            throw throwable;
        }
    }

    @Override
    public final void \u6293\u624b(IBinder iBinder) {
        block7: {
            Iterator iterator = (\u5bf9\u4e00\u4e0b)\u6f0f\u6597.remove(iBinder);
            if (iterator == null) break block7;
            Iterator iterator2 = iterator;
            Iterator iterator3 = iterator2;
            ((\u5bf9\u4e00\u4e0b)((Object)iterator2)).\u6293\u624b.\u5bf9\u6807.remove(iBinder);
            try {
                iterator = ((AbstractCollection)((Object)iterator3)).iterator();
            }
            catch (Exception exception) {}
            while (true) {
                if (!iterator.hasNext()) break block7;
                break;
            }
            {
                \u843d\u5730.\u8d4b\u80fd((\u5c01\u88c5)((Object)iterator.next()));
                continue;
            }
        }
    }

    /*
     * Exception decompiling
     */
    @Override
    public final int \u6293\u624b(Intent var1_4, String var2_5) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 24[TRYBLOCK] [24 : 280->284)] java.lang.Exception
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
    @Override
    public final void \u95ed\u73af(String object, String string) {
        int n;
        Object[] objectArray;
        Object object2;
        ArrayList arrayList;
        Iterator<\u54c1\u724c> iterator = arrayList;
        try {
            arrayList = new ArrayList();
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = \u9ad8\u5730.\u6293\u624b.\u8d4b\u80fd;
            int n2 = 0;
            while (n2 < \u6241\u5e73\u53162.\u4e2d\u53f0) {
                object2 = object;
                objectArray = \u6241\u5e73\u53162.\u6293\u624b;
                n = n2++;
            }
        }
        catch (Exception exception) {
            return;
        }
        {
            \u54c1\u724c \u54c1\u724c2 = (\u54c1\u724c)objectArray[n];
            if (object2 != null && ((String)object).length() != 0 && !Intrinsics.areEqual((Object)\u54c1\u724c2.\u8d4b\u80fd, (Object)object) || string != null && string.length() != 0 && !Intrinsics.areEqual((Object)\u54c1\u724c2.\u4e2d\u53f0, (Object)string)) continue;
            ((ArrayList)((Object)iterator)).add(\u54c1\u724c2);
            continue;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            object = (\u54c1\u724c)iterator.next();
            try {
                int n3 = ((\u54c1\u724c)object).\u5e73\u53f0;
                if (n3 > 0) {
                    Process.killProcess((int)n3);
                }
                object = ((\u54c1\u724c)object).\u7ed9\u5230;
                if (object == null) continue;
            }
            catch (Exception exception) {}
            object.\u6f0f\u6597();
        }
    }

    @Override
    public final boolean \u6f0f\u6597(String string, String string2) {
        return \u516c\u5173.\u6293\u624b.\u6f0f\u6597(string, string2);
    }

    @Override
    public final void \u95ed\u73af() {
        \u9ad8\u5730.\u8d4b\u80fd();
    }

    @Override
    public final IBinder \u95ed\u73af(Intent intent, String object) {
        block8: {
            block7: {
                Binder binder;
                block6: {
                    try {
                        binder = \u5408\u529b.\u8d4b\u80fd(intent);
                        if (binder != null) break block6;
                        return null;
                    }
                    catch (Exception exception) {}
                }
                \u5408\u529b \u5408\u529b2 = binder;
                object = \u9ad8\u5730.\u8d4b\u80fd(((ServiceInfo)\u5408\u529b2).processName, (String)object);
                if (object == null) break block7;
                binder = (\u53d8\u9769)((Object)((\u54c1\u724c)object).\u5bf9\u9f50.\u8d4b\u80fd(binder.name.hashCode()));
                if (binder == null) break block7;
                return (IBinder)binder.\u843d\u5730.get(new Intent.FilterComparison(intent));
                break block8;
            }
            return null;
        }
        return null;
    }

    @Override
    public final void \u5e73\u53f0(String string) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u5347\u7ea7(string));
    }

    @Override
    public final void \u8d4b\u80fd(String string, String string2, String string3) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u5408\u529b.\u4e2d\u53f0(string, string2, string3));
    }

    /*
     * Exception decompiling
     */
    @Override
    public final ArrayList \u6f0f\u6597(int var1_1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 11[TRYBLOCK] [11 : 106->110)] java.lang.Exception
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

    public static final ProviderInfo \u8d4b\u80fd(String string, PackageManager packageManager) {
        return packageManager.resolveContentProvider(string, 512);
    }

    public static final ResolveInfo \u6293\u624b(Intent intent, PackageManager packageManager) {
        return packageManager.resolveService(intent, 512);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(\u54c1\u724c \u54c1\u724c2, ServiceInfo serviceInfo, Intent intent) {
        \u53d8\u9769 \u53d8\u97692;
        block7: {
            \u53d8\u9769 \u53d8\u97693;
            \u54c1\u724c \u54c1\u724c3;
            try {
                \u53d8\u97692 = (\u53d8\u9769)((Object)\u54c1\u724c2.\u5bf9\u9f50.\u8d4b\u80fd(serviceInfo.name.hashCode()));
                if (\u53d8\u97692 != null) break block7;
                \u54c1\u724c3 = \u54c1\u724c2;
            }
            catch (Exception exception) {
                return;
            }
            \u53d8\u97692 = \u53d8\u97693;
            \u53d8\u97693 = new \u53d8\u9769(\u54c1\u724c2, serviceInfo);
            \u54c1\u724c3.\u5bf9\u9f50.\u8d4b\u80fd(serviceInfo.name.hashCode(), (Object)\u53d8\u97692);
        }
        \u54c1\u724c \u54c1\u724c4 = \u54c1\u724c2;
        \u53d8\u9769 \u53d8\u97694 = \u53d8\u97692;
        \u53d8\u9769 \u53d8\u97695 = \u53d8\u97694;
        int n = \u53d8\u97694.\u95ed\u73af + 1;
        \u53d8\u97695.\u95ed\u73af = n;
        \u6fc0\u6d3b \u6fc0\u6d3b2 = \u54c1\u724c4.\u7ed9\u5230;
        if (\u6fc0\u6d3b2 == null) return;
        \u6fc0\u6d3b2.\u8d4b\u80fd(serviceInfo.name, intent, (IBinder)\u53d8\u97692, n);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(\u54c1\u724c \u54c1\u724c2, \u53d8\u9769 \u53d8\u97692, ServiceInfo serviceInfo) {
        try {
            \u6fc0\u6d3b \u6fc0\u6d3b2 = \u54c1\u724c2.\u7ed9\u5230;
            if (\u6fc0\u6d3b2 != null) {
                \u6fc0\u6d3b2.\u6c89\u6dc0((IBinder)\u53d8\u97692);
            }
            \u54c1\u724c2.\u5bf9\u9f50.\u6293\u624b(serviceInfo.name.hashCode());
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u5e73\u53f0(IBinder iBinder) {
        try {
            \u6fc0\u6d3b \u6fc0\u6d3b2 = ((\u53d8\u9769)iBinder).\u8d4b\u80fd.\u7ed9\u5230;
            if (\u6fc0\u6d3b2 != null) {
                \u6fc0\u6d3b2.\u6c89\u6dc0(iBinder);
            }
            ((\u53d8\u9769)iBinder).\u8d4b\u80fd.\u5bf9\u9f50.\u6293\u624b(((\u53d8\u9769)iBinder).\u6293\u624b.name.hashCode());
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static final Unit \u8d4b\u80fd(Object object, ComponentName componentName, IBinder iBinder) {
        ((IServiceConnection)object).connected(componentName, iBinder, null, false);
        return Unit.INSTANCE;
    }

    public static final Unit \u6293\u624b(Object object, ComponentName componentName, IBinder iBinder) {
        ((IServiceConnection)object).connected(componentName, iBinder, false);
        return Unit.INSTANCE;
    }

    public static final Unit \u4e2d\u53f0(Object object, ComponentName componentName, IBinder iBinder) {
        ((IServiceConnection)object).connected(componentName, iBinder);
        return Unit.INSTANCE;
    }

    public static final Unit \u95ed\u73af(Object object, ComponentName componentName, IBinder iBinder) {
        return Unit.INSTANCE;
    }

    public static final void \u8d4b\u80fd(\u53d8\u9769 \u53d8\u97692, \u54c1\u724c \u54c1\u724c2, IBinder iBinder) {
        block8: {
            IBinder[] iBinderArray = \u53d8\u97692.\u6f0f\u6597.toArray(new IBinder[0]);
            int n = iBinderArray.length;
            for (int i = 0; i < n; ++i) {
                try {
                    if (iBinderArray[i].isBinderAlive()) continue;
                }
                catch (Exception exception) {
                    break block8;
                }
                \u53d8\u9769 \u53d8\u97693 = \u53d8\u97692;
                \u54c1\u724c2.\u540c\u6b65.remove(iBinder);
                \u53d8\u97693.\u6f0f\u6597.remove(iBinder);
                \u4e2d\u53f0.remove(iBinder);
            }
            return;
        }
    }

    public static final void \u8d4b\u80fd(IBinder iBinder, \u53d8\u9769 \u53d8\u97692, Pair pair) {
        \u53d8\u9769 \u53d8\u97693;
        try {
            \u53d8\u97693 = \u53d8\u97692;
            iBinder = IServiceConnection.Stub.asInterface((IBinder)iBinder);
        }
        catch (Throwable throwable) {
            return;
        }
        \u53d8\u97692 = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)\u53d8\u97693.\u6293\u624b);
        \u95ed\u73af.invoke((Object)iBinder, (Object)\u53d8\u97692, pair.getSecond());
    }

    public static final void \u8d4b\u80fd(\u53d8\u9769 \u53d8\u97692, Intent intent, IBinder object, \u54c1\u724c \u54c1\u724c2) {
        block4: {
            \u54c1\u724c \u54c1\u724c3;
            try {
                \u54c1\u724c3 = \u54c1\u724c2;
                \u53d8\u97692.\u843d\u5730.put(new Intent.FilterComparison(intent), object);
            }
            catch (Exception exception) {}
            object = \u54c1\u724c3.\u7ed9\u5230;
            if (object == null) break block4;
            object.\u8d4b\u80fd((IBinder)\u53d8\u97692, intent);
            return;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(\u53d8\u9769 var0, IBinder var1_1) {
        try {
            v0 = var0;
            v1 = v0;
            v2 = v0;
            v0.\u6f0f\u6597.remove(var1_1);
        }
        catch (Exception v3) {
            return;
        }
        {
            v2.\u8d4b\u80fd.\u540c\u6b65.remove(var1_1);
        }
        {
            if (v1.\u6f0f\u6597.isEmpty() == false) return;
            var1_1 = var0.\u8d4b\u80fd.\u7ed9\u5230;
            if (var1_1 == null) return;
        }
        {
            if (var1_1.asBinder().isBinderAlive() == false) return;
        }
        {
            var2_2 = var0.\u4e2d\u53f0;
            if (var2_2 != null && (var2_2 = (Intent)var2_2.getFirst()) != null) ** GOTO lbl18
        }
        {
            var2_2 = new Intent().setComponent(\u6253\u78e8.\u8d4b\u80fd((ComponentInfo)var0.\u6293\u624b));
lbl18:
            // 2 sources

            var1_1.\u6293\u624b((IBinder)var0, (Intent)var2_2);
            if (var0.\u95ed\u73af > 0) return;
            v4 = var1_1;
            v5 = var0;
            v6 = v5;
            v5.\u8d4b\u80fd.\u5bf9\u9f50.\u6293\u624b(var0.\u6293\u624b.name.hashCode());
        }
        {
            v4.\u6c89\u6dc0((IBinder)v6);
            return;
        }
    }

    public static final void \u8d4b\u80fd(IBinder iBinder, Intent intent, IBinder iBinder2, IBinder iBinder3) {
        try {
            ((\u53d8\u9769)iBinder).\u4e2d\u53f0 = new Pair((Object)intent, (Object)iBinder2);
            \u95ed\u73af.invoke((Object)IServiceConnection.Stub.asInterface((IBinder)iBinder3), (Object)\u6253\u78e8.\u8d4b\u80fd((ComponentInfo)((\u53d8\u9769)iBinder).\u6293\u624b), (Object)iBinder2);
        }
        catch (Throwable throwable) {
            return;
        }
    }

    public static final ServiceInfo \u8d4b\u80fd(ComponentName componentName, PackageManager packageManager) {
        return packageManager.getServiceInfo(componentName, 512);
    }

    public static final List \u8d4b\u80fd(Intent intent, PackageManager packageManager) {
        return packageManager.queryBroadcastReceivers(intent, 0);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u5347\u7ea7(String object) {
        block5: {
            Object object2;
            \u5408\u529b \u5408\u529b2 = \u6293\u624b;
            try {
                // empty try
            }
            catch (Throwable throwable) {
                object = Result.constructor-impl((Object)ResultKt.createFailure((Throwable)throwable));
                break block5;
            }
            {
                if (Intrinsics.areEqual((Object)\u9ad8\u5730.\u843d\u5730, (Object)object)) {
                    return;
                }
                object2 = object;
                \u5408\u529b \u5408\u529b3 = \u5408\u529b2;
                \u9ad8\u5730.\u843d\u5730 = object;
                object = null;
                \u5408\u529b2 = null;
                \u5408\u529b3.getClass();
            }
            {
                \u5408\u529b.\u6293\u624b((String)object2, (String)object, (String)((Object)\u5408\u529b2));
                object = Result.constructor-impl((Object)Unit.INSTANCE);
            }
        }
        Result.exceptionOrNull-impl((Object)object);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u4e2d\u53f0(String object, String string, String string2) {
        block7: {
            Throwable throwable2;
            block6: {
                \u5408\u529b \u5408\u529b2 = \u6293\u624b;
                try {
                    // empty try
                }
                catch (Throwable throwable2) {
                    break block6;
                }
                if (string == null || string.length() == 0) {
                    string = null;
                }
                if (string2 == null || string2.length() == 0) {
                    string2 = null;
                }
                \u5408\u529b2.getClass();
                {
                    \u5408\u529b.\u6293\u624b((String)object, string, string2);
                    object = Result.constructor-impl((Object)Unit.INSTANCE);
                    break block7;
                }
            }
            object = Result.constructor-impl((Object)ResultKt.createFailure((Throwable)throwable2));
        }
        Result.exceptionOrNull-impl((Object)object);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static {
        Function3 function3;
        \u6293\u624b = new \u5408\u529b();
        \u4e2d\u53f0 = new ConcurrentHashMap();
        try {
            Function3 function32;
            if (\u62bd\u8c61.\u843d\u5730) {
                boolean bl = false;
                if (\u62bd\u8c61.\u5bf9\u6807) {
                    \u771f\u9999.\u8d4b\u80fd(Bundle.class, "intentClass", null);
                    try {
                        bl = Class.forName("android.app.IBinderSession", false, IBinder.class.getClassLoader()).isInterface();
                    }
                    catch (Exception exception) {
                        bl = false;
                    }
                }
                function32 = bl ? \u5408\u529b::\u8d4b\u80fd : \u5408\u529b::\u6293\u624b;
            } else {
                function32 = \u5408\u529b::\u4e2d\u53f0;
            }
            function3 = function32;
        }
        catch (Throwable throwable) {}
        function3 = \u5408\u529b::\u95ed\u73af;
        \u95ed\u73af = function3;
        \u843d\u5730 = new \u6218\u5f79();
        \u6f0f\u6597 = new ConcurrentHashMap();
    }

    public static ServiceInfo \u8d4b\u80fd(Intent intent) {
        ResolveInfo resolveInfo = (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(\u8fb9\u754c.\u6293\u624b.\u6293\u624b(intent, null, 0)));
        if (resolveInfo != null) {
            return resolveInfo.serviceInfo;
        }
        if ((intent = (ResolveInfo)\u98ce\u53e3.\u8d4b\u80fd(arg_0 -> \u5408\u529b.\u6293\u624b(intent, arg_0))) != null) {
            intent = intent.serviceInfo;
            if (\u8fb9\u754c.\u95ed\u73af.containsKey(intent.packageName)) {
                return intent;
            }
        }
        return null;
    }

    public static void \u6293\u624b(String string, String string2, String string3) {
        Object[] objectArray = \u9ad8\u5730.\u6293\u624b.\u8d4b\u80fd.\u8d4b\u80fd();
        int n = objectArray.length;
        for (int i = 0; i < n; ++i) {
            Object object = (\u54c1\u724c)objectArray[i];
            if (string2 != null && !Intrinsics.areEqual((Object)((\u54c1\u724c)object).\u8d4b\u80fd, (Object)string2) || string3 != null && !Intrinsics.areEqual((Object)((\u54c1\u724c)object).\u4e2d\u53f0, (Object)string3) || (object = ((\u54c1\u724c)object).\u7ed9\u5230) == null) continue;
            object.\u54cd\u5e94(string);
        }
        \u9ad8\u7a7a.\u8d4b\u80fd(string, string2, string3);
    }
}

