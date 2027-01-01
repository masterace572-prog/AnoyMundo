/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityThread
 *  android.app.Application
 *  android.app.IActivityManager
 *  android.app.Instrumentation
 *  android.app.LoadedApk
 *  android.app.Service
 *  android.content.Context
 *  android.content.Intent
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager
 *  android.os.ConditionVariable
 *  android.os.Handler
 *  android.os.HandlerThread
 *  android.os.IBinder
 *  android.os.IInterface
 *  android.os.Looper
 *  android.os.Process
 *  android.security.net.config.NetworkSecurityConfigProvider
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function0
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.ActivityThread;
import android.app.Application;
import android.app.IActivityManager;
import android.app.Instrumentation;
import android.app.LoadedApk;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.ConditionVariable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Process;
import android.security.net.config.NetworkSecurityConfigProvider;
import java.io.File;
import java.io.Serializable;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net_62v.external.\u8d4b\u80fd;
import top.bienvenido.date_24323.\u4e0a\u9650;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u4e0b\u9650;
import top.bienvenido.date_24323.\u4f17\u7b79;
import top.bienvenido.date_24323.\u5171\u5efa;
import top.bienvenido.date_24323.\u534f\u8c03;
import top.bienvenido.date_24323.\u56de\u6eaf;
import top.bienvenido.date_24323.\u5e38\u6001\u5316;
import top.bienvenido.date_24323.\u5e74\u6846;
import top.bienvenido.date_24323.\u5f71\u54cd\u529b;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62a5\u5907;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u63d0\u8c03\u5b50;
import top.bienvenido.date_24323.\u652f\u6301;
import top.bienvenido.date_24323.\u6613\u7528\u6027;
import top.bienvenido.date_24323.\u6a2a\u5411;
import top.bienvenido.date_24323.\u6bcd\u4f53;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u6d3b\u8dc3;
import top.bienvenido.date_24323.\u6d41\u91cf;
import top.bienvenido.date_24323.\u6fc0\u52b1;
import top.bienvenido.date_24323.\u7559\u5b58;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u77ed\u5e73\u5feb;
import top.bienvenido.date_24323.\u798f\u62a5;
import top.bienvenido.date_24323.\u7a7f\u68ad;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u7ec4\u5c40;
import top.bienvenido.date_24323.\u8026\u5408;
import top.bienvenido.date_24323.\u8026\u5408\u6027;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8585\u7f8a\u6bdb;
import top.bienvenido.date_24323.\u8bc4\u5ba1;
import top.bienvenido.date_24323.\u8bd5\u70b9;
import top.bienvenido.date_24323.\u8c03\u6027;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u8de8\u754c;
import top.bienvenido.date_24323.\u8f6c\u5316;
import top.bienvenido.date_24323.\u901a\u6652;
import top.bienvenido.date_24323.\u9020\u4e8b;
import top.bienvenido.date_24323.\u9020\u8840;
import top.bienvenido.date_24323.\u9080\u8bf7;
import top.bienvenido.date_24323.\u914d\u79f0;
import top.bienvenido.date_24323.\u94f8\u9020;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.initialize.MNative;

public final class \u6bb5\u4f4d
extends \u6fc0\u52b1 {
    public static final \u6bb5\u4f4d \u6293\u624b;
    public static final ActivityThread \u4e2d\u53f0;
    public static final Handler \u95ed\u73af;
    public static final \u81ea\u6d3d \u843d\u5730;
    public static final Object \u6f0f\u6597;
    public static final \u81ea\u6d3d \u6c89\u6dc0;
    public static final \u81ea\u6d3d \u7ed9\u5230;
    public static final \u81ea\u6d3d \u5e73\u53f0;
    public static final \u81ea\u6d3d \u54cd\u5e94;
    public static final \u81ea\u6d3d \u540c\u6b65;
    public static final \u81ea\u6d3d \u5bf9\u9f50;
    public static final \u81ea\u6d3d \u5bf9\u6807;
    public static final ConditionVariable \u8fed\u4ee3;
    public static Function0 \u4f18\u5316;
    public static final \u81ea\u6d3d \u8ddf\u8fdb;
    public static Function0 \u5347\u7ea7;
    public static final Map \u4ea4\u4ed8;
    public static final \u81ea\u6d3d \u805a\u7126;
    public static final Class \u5012\u903c;
    public static final \u81ea\u6d3d \u590d\u76d8;
    public static final \u81ea\u6d3d \u68b3\u7406;
    public static final \u81ea\u6d3d \u8f93\u51fa;
    public static final \u81ea\u6d3d \u63d0\u70bc;
    public static final Constructor \u5305\u88c5;
    public static final Map \u4e0a\u5347;
    public static final \u8d77\u98de \u65b9\u6848;

    /*
     * Exception decompiling
     */
    public final void \u805a\u7126() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 7[TRYBLOCK] [7 : 73->77)] java.lang.Throwable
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
     * Unable to fully structure code
     */
    public final void \u5e73\u53f0() {
        block17: {
            v0 = this;
            v1 = \u964d\u7ea7.\u6293\u624b.submit((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u805a\u7126(), ()V)((\u6bb5\u4f4d)v0));
            this = (LoadedApk)\u6bb5\u4f4d.\u5347\u7ea7.invoke();
            v2 = \u6bb5\u4f4d.\u5e73\u53f0;
            v3 = this;
            var1_2 = \u6bb5\u4f4d.\u6f0f\u6597;
            v2.\u8d4b\u80fd(var1_2, (Object)v3.getApplicationInfo());
            \u6bb5\u4f4d.\u54cd\u5e94.\u8d4b\u80fd(var1_2, (Object)this);
            v1.get();
            v4 = \u6bb5\u4f4d.\u5bf9\u9f50;
            v5 = this;
            v6 = new Object[2];
            this = v6;
            v6[0] = Boolean.FALSE;
            v6[1] = null;
            this = (Application)v4.\u8d4b\u80fd((Object)v5, (Object[])this);
            var1_2 = \u6bb5\u4f4d.\u5bf9\u6807;
            var2_3 = \u6bb5\u4f4d.\u4e2d\u53f0;
            var1_2.\u8d4b\u80fd((Object)var2_3, (Object)this);
            \u6bb5\u4f4d.\u8d4b\u80fd(this);
            var1_2 = var2_3.getInstrumentation();
            try {
                var1_2.callApplicationOnCreate(this);
            }
            catch (Throwable var2_4) {
                var1_2.onException((Object)this, var2_4);
            }
            ** try [egrp 11[TRYBLOCK] [22, 21 : 128->131)] { 
lbl41:
            // 1 sources

            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u54cd\u5e94(), ()V)());
lbl44:
            // 2 sources

            while (true) {
                continue;
                break;
            }
lbl-1000:
            // 12 sources

            {
                catch (Throwable var0_1) {
                    break block17;
                }
lbl48:
                // 12 sources

                catch (Exception v7) {
                    ** continue;
                }
            }
        }
        \u6bb5\u4f4d.\u8fed\u4ee3.open();
        throw var0_1;
        \u6bb5\u4f4d.\u8fed\u4ee3.open();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(String object, String string, String string2, boolean bl, String string3) {
        try {
            \u6c34\u4f4d.\u6293\u624b = object;
            \u6c34\u4f4d.\u4e2d\u53f0 = string;
            \u6c34\u4f4d.\u95ed\u73af = string2;
            \u6c34\u4f4d.\u6f0f\u6597 = bl;
            object = \u6253\u78e8.\u8d4b\u80fd(\u798f\u62a5.\u8d4b\u80fd, new String[]{object, string2});
        }
        catch (Exception exception) {
            return;
        }
        {
            if (((File)object).mkdirs()) {
                \u8f6c\u5316.\u8d4b\u80fd((File)object);
            }
            \u6c34\u4f4d.\u843d\u5730 = ((File)object).getAbsolutePath();
            \u6c34\u4f4d.\u8d4b\u80fd = true;
            \u6c34\u4f4d.\u7ed9\u5230 = string3;
            \u95ed\u73af.post(this::\u5e73\u53f0);
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, Intent intent) {
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u4e2d\u53f0(iBinder, intent));
    }

    @Override
    public final void \u6293\u624b(IBinder iBinder, Intent intent) {
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u95ed\u73af(iBinder, intent));
    }

    @Override
    public final void \u6c89\u6dc0(IBinder iBinder) {
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u5e73\u53f0(iBinder));
    }

    @Override
    public final void \u6f0f\u6597() {
        Process.killProcess((int)Process.myPid());
    }

    @Override
    public final IBinder \u5bf9\u9f50(String string) {
        block8: {
            Object object;
            block7: {
                try {
                    \u8fed\u4ee3.block(10000L);
                }
                catch (Exception exception) {
                    return null;
                }
                object = \u65b9\u6848;
                Map map = \u4e0a\u5347;
                Constructor constructor = \u5305\u88c5;
                Integer n = \u98ce\u53e3.\u95ed\u73af;
                string = map.get(constructor.newInstance(string, n));
                if (string != null) break block7;
                return null;
            }
            object = (IInterface)((\u8d77\u98de)object).\u6293\u624b.\u8d4b\u80fd(string);
            if (object != null) break block8;
            return null;
        }
        return object.asBinder();
    }

    @Override
    public final void \u54cd\u5e94(String string) {
        \u6c34\u4f4d.\u7ed9\u5230 = string;
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u6bb5\u4f4d.\u4ea4\u4ed8(\u6c34\u4f4d.\u7ed9\u5230));
    }

    public static final Unit \u5bf9\u9f50() {
        return Unit.INSTANCE;
    }

    public static final void \u5bf9\u6807() {
        try {
            \u8de8\u754c.\u6293\u624b.\u8d4b\u80fd();
            return;
        }
        catch (Throwable throwable) {
            return;
        }
    }

    public static final void \u8fed\u4ee3() {
        try {
            \u901a\u6652.\u6293\u624b.\u8d4b\u80fd();
            return;
        }
        catch (Throwable throwable) {
            return;
        }
    }

    public static final void \u4f18\u5316() {
        int n = 20;
        \u96c6\u6210[] \u96c6\u6210Array = new \u96c6\u6210[20];
        \u96c6\u6210 \u96c6\u62102 = \u652f\u6301.\u6293\u624b;
        \u96c6\u6210Array[0] = \u96c6\u62102;
        \u96c6\u62102 = \u5e74\u6846.\u6293\u624b;
        \u96c6\u6210Array[1] = \u96c6\u62102;
        \u96c6\u62102 = \u77ed\u5e73\u5feb.\u6293\u624b;
        \u96c6\u6210Array[2] = \u96c6\u62102;
        \u96c6\u62102 = \u63d0\u8c03\u5b50.\u6293\u624b;
        \u96c6\u6210Array[3] = \u96c6\u62102;
        \u96c6\u62102 = \u6d41\u91cf.\u6293\u624b;
        \u96c6\u6210Array[4] = \u96c6\u62102;
        \u96c6\u62102 = \u8026\u5408\u6027.\u6293\u624b;
        \u96c6\u6210Array[5] = \u96c6\u62102;
        \u96c6\u62102 = \u8bc4\u5ba1.\u6293\u624b;
        \u96c6\u6210Array[6] = \u96c6\u62102;
        \u96c6\u62102 = \u62a5\u5907.\u6293\u624b;
        \u96c6\u6210Array[7] = \u96c6\u62102;
        \u96c6\u62102 = \u7a7f\u68ad.\u6293\u624b;
        \u96c6\u6210Array[8] = \u96c6\u62102;
        \u96c6\u62102 = \u8026\u5408.\u6293\u624b;
        \u96c6\u6210Array[9] = \u96c6\u62102;
        \u96c6\u62102 = \u56de\u6eaf.\u6293\u624b;
        \u96c6\u6210Array[10] = \u96c6\u62102;
        \u96c6\u62102 = \u9020\u8840.\u6293\u624b;
        \u96c6\u6210Array[11] = \u96c6\u62102;
        \u96c6\u62102 = \u9020\u4e8b.\u6293\u624b;
        \u96c6\u6210Array[12] = \u96c6\u62102;
        \u96c6\u62102 = \u4f17\u7b79.\u6293\u624b;
        \u96c6\u6210Array[13] = \u96c6\u62102;
        \u96c6\u62102 = \u6d3b\u8dc3.\u6293\u624b;
        \u96c6\u6210Array[14] = \u96c6\u62102;
        \u96c6\u62102 = \u914d\u79f0.\u6293\u624b;
        \u96c6\u6210Array[15] = \u96c6\u62102;
        \u96c6\u62102 = \u6bcd\u4f53.\u6293\u624b;
        \u96c6\u6210Array[16] = \u96c6\u62102;
        \u96c6\u62102 = \u8bd5\u70b9.\u6293\u624b;
        \u96c6\u6210Array[17] = \u96c6\u62102;
        \u96c6\u62102 = \u5f71\u54cd\u529b.\u6293\u624b;
        \u96c6\u6210Array[18] = \u96c6\u62102;
        \u96c6\u62102 = \u6613\u7528\u6027.\u6293\u624b;
        \u96c6\u6210Array[19] = \u96c6\u62102;
        for (int i = 0; i < n; ++i) {
            try {
                \u96c6\u6210Array[i].\u8d4b\u80fd();
                continue;
            }
            catch (Throwable throwable) {}
        }
    }

    public static final void \u8ddf\u8fdb() {
        if (\u62bd\u8c61.\u95ed\u73af) {
            try {
                \u8585\u7f8a\u6bdb.\u6293\u624b.\u8d4b\u80fd();
            }
            catch (Throwable throwable) {}
            if (\u62bd\u8c61.\u6f0f\u6597) {
                try {
                    \u5171\u5efa.\u6293\u624b.\u8d4b\u80fd();
                }
                catch (Throwable throwable) {}
                if (\u62bd\u8c61.\u6c89\u6dc0) {
                    try {
                        \u534f\u8c03.\u6293\u624b.\u8d4b\u80fd();
                    }
                    catch (Throwable throwable) {}
                    if (\u62bd\u8c61.\u8ddf\u8fdb && \u62bd\u8c61.\u5e73\u53f0) {
                        try {
                            \u9080\u8bf7.\u6293\u624b.\u8d4b\u80fd();
                        }
                        catch (Throwable throwable) {}
                    }
                }
            }
        }
        \u5e38\u6001\u5316.\u8d4b\u80fd();
    }

    public static final void \u8d4b\u80fd(Thread.UncaughtExceptionHandler uncaughtExceptionHandler, Thread thread, Throwable throwable) {
        if (Intrinsics.areEqual((Object)thread.getName(), (Object)"application-accelerate-Thread") && thread instanceof HandlerThread) {
            ((HandlerThread)thread).getLooper().quit();
            return;
        }
        if (uncaughtExceptionHandler != null) {
            uncaughtExceptionHandler.uncaughtException(thread, throwable);
            return;
        }
        throw throwable;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u5347\u7ea7() {
        try {
            // empty try
        }
        catch (Throwable v0) {
            return;
        }
        var0 = 1003;
        {
            if (!\u62bd\u8c61.\u5e73\u53f0) ** GOTO lbl-1000
            var1_2 /* !! */  = \u98ce\u53e3.\u8d4b\u80fd.getAttributionSource();
            ** GOTO lbl15
        }
lbl-1000:
        // 1 sources

        {
            if (\u62bd\u8c61.\u6f0f\u6597) ** GOTO lbl14
        }
        var1_2 /* !! */  = v1;
        {
            block7: {
                v1 = new \u4e0a\u9650();
                break block7;
lbl14:
                // 1 sources

                var1_2 /* !! */  = null;
            }
            v2 = var0;
        }
        var0_1 = v3;
        {
            v3 = new \u4e0b\u9650();
            MNative.\u8d4b\u80fd(v2, (Serializable)new Object[]{\u98ce\u53e3.\u6293\u624b, var1_2 /* !! */ , var0_1});
        }
        {
            if (\u62bd\u8c61.\u4ea4\u4ed8 == false) return;
            Thread.setDefaultUncaughtExceptionHandler((Thread.UncaughtExceptionHandler)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Thread;Ljava/lang/Throwable;)V, \u8d4b\u80fd(java.lang.Thread$UncaughtExceptionHandler java.lang.Thread java.lang.Throwable ), (Ljava/lang/Thread;Ljava/lang/Throwable;)V)((Thread.UncaughtExceptionHandler)Thread.getDefaultUncaughtExceptionHandler()));
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(Future[] object) {
        block6: {
            try {
                int n = ((Future[])object).length;
                for (int i = 0; i < n; ++i) {
                    object[i].get();
                }
            }
            catch (Exception exception) {
                return;
            }
            {
                continue;
            }
            object = \u7ec4\u5c40.\u8d4b\u80fd;
            if (object == null) break block6;
            object.\u8d4b\u80fd.onInitialized();
        }
        \u6d1e\u81ea\u8eab.\u8d4b\u80fd();
    }

    public static final Unit \u540c\u6b65() {
        \u4f18\u5316 = \u6bb5\u4f4d::\u5bf9\u9f50;
        try {}
        catch (Exception exception) {}
        Object object = \u6bb5\u4f4d::\u5bf9\u6807;
        ExecutorService executorService = \u964d\u7ea7.\u6293\u624b;
        ExecutorService executorService2 = executorService;
        ExecutorService executorService3 = executorService;
        ExecutorService executorService4 = executorService;
        ExecutorService executorService5 = executorService;
        object = executorService.submit((Runnable)object);
        Future<?> future = executorService3.submit(\u6bb5\u4f4d::\u8fed\u4ee3);
        Future<?> future2 = executorService4.submit(\u6bb5\u4f4d::\u4f18\u5316);
        Future<?> future3 = executorService5.submit(\u6bb5\u4f4d::\u8ddf\u8fdb);
        Future<?> future4 = executorService2.submit(\u6bb5\u4f4d::\u5347\u7ea7);
        Future[] futureArray = new Future[5];
        Future[] futureArray2 = futureArray;
        futureArray[0] = object;
        futureArray[1] = future;
        futureArray[2] = future2;
        futureArray[3] = future3;
        futureArray[4] = future4;
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u8d4b\u80fd(futureArray2));
        return Unit.INSTANCE;
    }

    public static final PackageInfo \u8d4b\u80fd(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u4e2d\u53f0(string, 8);
    }

    public static final PackageInfo \u8d4b\u80fd(String string, PackageManager packageManager) {
        return packageManager.getPackageInfo(string, 520);
    }

    public static final String \u6293\u624b(String string, \u94f8\u9020 \u94f8\u90202) {
        return \u94f8\u90202.\u8fed\u4ee3(string);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u54cd\u5e94() {
        Object object;
        try {
            \u8d4b\u80fd \u8d4b\u80fd2 = \u7ec4\u5c40.\u8d4b\u80fd;
            boolean bl = \u8d4b\u80fd2 != null ? \u8d4b\u80fd2.\u8d4b\u80fd.shouldInterpretFacebookBrowser() : false;
            if (bl) {
                \u7559\u5b58.\u8d4b\u80fd();
            }
            object = \u7ec4\u5c40.\u8d4b\u80fd;
            if (object == null) return;
        }
        catch (Throwable throwable) {
            return;
        }
        \u8d4b\u80fd \u8d4b\u80fd3 = object;
        object = \u6c34\u4f4d.\u6293\u624b;
        String string = \u6c34\u4f4d.\u4e2d\u53f0;
        String string2 = \u6c34\u4f4d.\u95ed\u73af;
        \u8d4b\u80fd3.\u8d4b\u80fd.onCreate((String)object, string, string2);
    }

    public static final LoadedApk \u8d4b\u80fd(LoadedApk loadedApk) {
        return loadedApk;
    }

    public static final LoadedApk \u4ea4\u4ed8() {
        Context context = \u98ce\u53e3.\u8d4b\u80fd.createPackageContext(\u6c34\u4f4d.\u6293\u624b, 3);
        LoadedApk loadedApk = (LoadedApk)new \u8d77\u98de((String)"mPackageInfo").\u6293\u624b.\u8d4b\u80fd(context);
        \u5347\u7ea7 = () -> \u6bb5\u4f4d.\u8d4b\u80fd(loadedApk);
        if (\u62bd\u8c61.\u6f0f\u6597) {
            try {
                NetworkSecurityConfigProvider.install((Context)context);
                return loadedApk;
            }
            catch (Throwable throwable) {
                return loadedApk;
            }
        }
        return loadedApk;
    }

    public static final boolean \u8d4b\u80fd(IBinder iBinder, Intent intent, IBinder iBinder2, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u8d4b\u80fd(iBinder, intent, iBinder2);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static final void \u4e2d\u53f0(IBinder iBinder, Intent intent) {
        Service service;
        try {
            service = (Service)\u4ea4\u4ed8.get(iBinder);
            if (service == null) return;
        }
        catch (Exception exception) {}
        Intent intent2 = intent;
        intent2.setExtrasClassLoader(service.getClassLoader());
        service = service.onBind(intent2);
        \u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u6bb5\u4f4d.\u8d4b\u80fd(iBinder, intent, (IBinder)service, arg_0));
        return;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u95ed\u73af(IBinder iBinder, Intent intent) {
        try {
            iBinder = (Service)\u4ea4\u4ed8.get(iBinder);
            if (iBinder == null) {
                return;
            }
            if (intent != null) {
                intent.setExtrasClassLoader(iBinder.getClassLoader());
            } else {
                intent = null;
            }
            iBinder.onUnbind(intent);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static final void \u6293\u624b(IBinder iBinder, Intent intent, int n) {
        try {
            iBinder = (Service)\u4ea4\u4ed8.get(iBinder);
            if (iBinder == null) return;
        }
        catch (Exception exception) {
            return;
        }
        Intent intent2 = intent;
        intent2.setExtrasClassLoader(iBinder.getClassLoader());
        iBinder.onStartCommand(intent2, 0, n);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(String var0, Intent var1_1, IBinder var2_2, int var3_3) {
        try {
            var4_4 /* !! */  = (LoadedApk)\u6bb5\u4f4d.\u5347\u7ea7.invoke();
        }
        catch (Throwable v0) {
            return;
        }
        {
            v1 = \u6bb5\u4f4d.\u5bf9\u9f50;
            v2 = var4_4 /* !! */ ;
            var5_5 = \u6bb5\u4f4d.\u4e2d\u53f0;
        }
        {
            var6_6 /* !! */  = var5_5.getInstrumentation();
            v3 = new Object[2];
        }
        var7_7 = v3;
        {
            v3[0] = Boolean.FALSE;
            v3[1] = var6_6 /* !! */ ;
            var6_6 /* !! */  = v1.\u8d4b\u80fd((Object)v2, (Object[])var7_7);
            var7_7 = var4_4 /* !! */ .getClassLoader();
            if (!\u62bd\u8c61.\u6f0f\u6597) ** GOTO lbl-1000
            v4 = var4_4 /* !! */ .getAppFactory().instantiateService((ClassLoader)var7_7, var0, var1_1);
        }
lbl18:
        // 2 sources

        while (true) {
            var7_7 = v4;
            ** GOTO lbl25
            break;
        }
lbl-1000:
        // 1 sources

        {
            v5 = var7_7.loadClass(var0).getDeclaredConstructor(\u4e0b\u6c89.\u6293\u624b);
            v5.setAccessible(true);
            v4 = (Service)v5.newInstance(\u4e0b\u6c89.\u4e2d\u53f0);
            ** continue;
lbl25:
            // 1 sources

            v6 = var3_3;
            v7 = var7_7;
            var4_4 /* !! */  = \u6bb5\u4f4d.\u590d\u76d8.\u8d4b\u80fd((Object)null, new Object[]{var5_5, var4_4 /* !! */ });
            \u6bb5\u4f4d.\u68b3\u7406.\u8d4b\u80fd((Object)var4_4 /* !! */ , new Object[]{var7_7});
        }
        {
            var8_8 = (IActivityManager)\u8c03\u6027.\u8d4b\u80fd.get();
            \u6bb5\u4f4d.\u805a\u7126.\u8d4b\u80fd(var7_7, new Object[]{var4_4 /* !! */ , var5_5, var0, var2_2, var6_6 /* !! */ , var8_8});
        }
        {
            v7.onCreate();
            \u6bb5\u4f4d.\u4ea4\u4ed8.put(var2_2, var7_7);
        }
        if (v6 <= 0) return;
        if (var1_1 == null) return;
        {
            v8 = var2_2;
            v9 = var1_1;
            \u6bb5\u4f4d.\u6293\u624b.getClass();
        }
        {
            \u6bb5\u4f4d.\u8d4b\u80fd(v8, v9, var3_3);
            return;
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static final void \u5e73\u53f0(IBinder object) {
        Service service;
        try {
            service = (Service)\u4ea4\u4ed8.remove(object);
            if (service == null) return;
        }
        catch (Exception exception) {}
        Service service2 = service;
        service2.onDestroy();
        \u63d0\u70bc.\u8d4b\u80fd((Object)service, (Object)null);
        Object[] objectArray = service2.getBaseContext();
        if (!\u5012\u903c.isInstance(objectArray)) return;
        \u81ea\u6d3d \u81ea\u6d3d2 = \u8f93\u51fa;
        Object[] objectArray2 = objectArray;
        String string = service.getClass().getName();
        Object[] objectArray3 = new Object[2];
        objectArray = objectArray3;
        objectArray3[0] = string;
        objectArray3[1] = "Service";
        \u81ea\u6d3d2.\u8d4b\u80fd((Object)objectArray2, objectArray);
        return;
    }

    public static final void \u4ea4\u4ed8(String string) {
        \u6293\u624b.getClass();
        \u6bb5\u4f4d.\u5347\u7ea7(string);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static {
        Object object;
        block9: {
            Handler handler;
            Handler handler2;
            \u6293\u624b = new \u6bb5\u4f4d();
            object = ActivityThread.currentActivityThread();
            \u4e2d\u53f0 = object;
            try {
                if (!\u62bd\u8c61.\u5e73\u53f0) {
                    handler2 = (Handler)\u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "mH").\u8d4b\u80fd(object);
                }
                handler2 = object.getHandler();
            }
            catch (Throwable throwable) {}
            object = handler2;
            break block9;
            object = handler;
            handler = new Handler(Looper.getMainLooper());
        }
        \u95ed\u73af = object;
        Class[] classArray = new Class[2];
        object = classArray;
        classArray[0] = Context.class;
        classArray[1] = List.class;
        \u843d\u5730 = \u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "installContentProviders", object);
        object = \u4e2d\u53f0;
        \u6f0f\u6597 = new \u8d77\u98de((String)"mBoundApplication").\u6293\u624b.\u8d4b\u80fd(object);
        Class<?> clazz = \u6f0f\u6597.getClass();
        \u6c89\u6dc0 = \u771f\u9999.\u8d4b\u80fd(clazz, "providers");
        \u7ed9\u5230 = \u771f\u9999.\u8d4b\u80fd(clazz, "restrictedBackupMode");
        \u5e73\u53f0 = \u771f\u9999.\u8d4b\u80fd(clazz, "appInfo");
        \u54cd\u5e94 = \u771f\u9999.\u8d4b\u80fd(clazz, "info");
        \u540c\u6b65 = \u771f\u9999.\u8d4b\u80fd(clazz, "processName");
        Class[] classArray2 = LoadedApk.class;
        String string = \u62bd\u8c61.\u54cd\u5e94 ? "makeApplicationInner" : "makeApplication";
        Class[] classArray3 = classArray2;
        Class[] classArray4 = new Class[2];
        classArray2 = classArray4;
        classArray4[0] = Boolean.TYPE;
        classArray4[1] = Instrumentation.class;
        \u5bf9\u9f50 = \u771f\u9999.\u8d4b\u80fd((Class)classArray3, string, classArray2);
        \u5bf9\u6807 = \u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "mInitialApplication");
        \u8fed\u4ee3 = new ConditionVariable();
        \u4f18\u5316 = \u6bb5\u4f4d::\u540c\u6b65;
        Class[] classArray5 = new Class[1];
        classArray2 = classArray5;
        classArray5[0] = String.class;
        \u8ddf\u8fdb = \u771f\u9999.\u8d4b\u80fd(Process.class, "setArgV0", classArray2);
        \u5347\u7ea7 = \u6bb5\u4f4d::\u4ea4\u4ed8;
        \u4ea4\u4ed8 = (Map)\u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "mServices").\u8d4b\u80fd(object);
        Class[] classArray6 = new Class[6];
        object = classArray6;
        classArray6[0] = Context.class;
        classArray6[1] = ActivityThread.class;
        classArray6[2] = String.class;
        classArray6[3] = IBinder.class;
        classArray6[4] = Application.class;
        classArray6[5] = Object.class;
        \u805a\u7126 = \u771f\u9999.\u8d4b\u80fd(Service.class, "attach", object);
        try {
            object = Class.forName("android.app.ContextImpl");
        }
        catch (Exception exception) {
            object = Context.class;
        }
        Class[] classArray7 = \u5012\u903c = object;
        Class[] classArray8 = new Class[2];
        object = classArray8;
        classArray8[0] = ActivityThread.class;
        classArray8[1] = LoadedApk.class;
        \u590d\u76d8 = \u771f\u9999.\u8d4b\u80fd((Class)classArray7, "createAppContext", object);
        Class[] classArray9 = new Class[1];
        object = classArray9;
        classArray9[0] = Context.class;
        \u68b3\u7406 = \u771f\u9999.\u8d4b\u80fd((Class)\u5012\u903c, "setOuterContext", object);
        Class[] classArray10 = new Class[2];
        object = classArray10;
        classArray10[0] = String.class;
        classArray10[1] = String.class;
        \u8f93\u51fa = \u771f\u9999.\u8d4b\u80fd((Class)classArray7, "scheduleFinalCleanup", object);
        \u63d0\u70bc = \u771f\u9999.\u8d4b\u80fd(Service.class, "mToken");
        try {
            object = Class.forName(ActivityThread.class.getName() + "$ProviderKey").getDeclaredConstructor(String.class, Integer.TYPE);
            object.setAccessible(true);
        }
        catch (Exception exception) {
            object = null;
        }
        \u5305\u88c5 = object;
        \u4e0a\u5347 = (Map)\u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "mProviderMap").\u8d4b\u80fd(\u4e2d\u53f0);
        \u65b9\u6848 = new \u8d77\u98de("mProvider");
    }

    public static void \u8d4b\u80fd(Application application) {
        Object object = \u6f0f\u6597;
        if (!Intrinsics.areEqual((Object)\u7ed9\u5230.\u8d4b\u80fd(object), (Object)Boolean.TRUE) && (object = (List)\u6c89\u6dc0.\u8d4b\u80fd(object)) != null && !object.isEmpty()) {
            \u843d\u5730.\u8d4b\u80fd((Object)\u4e2d\u53f0, application, object);
            return;
        }
    }

    public static void \u8d4b\u80fd(IBinder iBinder, Intent intent, int n) {
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u6293\u624b(iBinder, intent, n));
    }

    /*
     * Exception decompiling
     */
    public static void \u5347\u7ea7(String var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 5[TRYBLOCK] [5 : 54->70)] java.lang.Exception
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
    public final void \u8d4b\u80fd(String string, Intent intent, IBinder iBinder, int n) {
        block5: {
            block4: {
                try {
                    if (!\u6c34\u4f4d.\u8d4b\u80fd) break block4;
                }
                catch (Exception exception) {}
                if (!\u4ea4\u4ed8.containsKey(iBinder)) break block5;
                if (n <= 0 || intent == null) break block4;
                \u6bb5\u4f4d.\u8d4b\u80fd(iBinder, intent, n);
                return;
                break block5;
            }
            return;
        }
        \u95ed\u73af.post(() -> \u6bb5\u4f4d.\u6293\u624b(string, intent, iBinder, n));
    }

    @Override
    public final void \u8d4b\u80fd(Intent intent, IBinder iBinder, String string) {
        if (string != null) {
            \u6a2a\u5411.\u8d4b\u80fd(intent, string);
            return;
        }
        \u6a2a\u5411.\u8d4b\u80fd(iBinder, intent);
    }
}

