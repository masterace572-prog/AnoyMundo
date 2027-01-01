/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.IInterface
 *  android.os.Service
 *  android.os.ServiceManager
 *  android.os.ServiceWithMetadata
 *  kotlin.TuplesKt
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Service;
import android.os.ServiceManager;
import android.os.ServiceWithMetadata;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5360\u573a\u666f;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u660e\u7ade\u4e89;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89c2\u884c\u4e1a;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8e1d\u90e8;

public final class \u6d1e\u81ea\u8eab {
    public static final \u6241\u5e73\u5316 \u8d4b\u80fd;
    public static final Map \u6293\u624b;

    public static final Service \u8d4b\u80fd(\u8e1d\u90e8 \u8e1d\u90e82) {
        new ServiceWithMetadata().service = \u8e1d\u90e82;
        return Service.serviceWithMetadata((ServiceWithMetadata)new ServiceWithMetadata());
    }

    public static final Service \u6293\u624b(\u8e1d\u90e8 \u8e1d\u90e82) {
        return Service.binder((IBinder)\u8e1d\u90e82);
    }

    static {
        Map map;
        \u8d4b\u80fd = new \u6241\u5e73\u5316(0);
        try {
            map = (Map)\u771f\u9999.\u4e2d\u53f0(ServiceManager.class, "sCache");
        }
        catch (Exception exception) {
            \u515c\u5e95 \u515c\u5e952;
            map = \u515c\u5e952;
            \u515c\u5e952 = new \u515c\u5e95(0);
        }
        \u6293\u624b = map;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd() {
        try {
            var0 = \u771f\u9999.\u8d4b\u80fd(ServiceManager.class, "sServiceManager");
        }
        catch (Throwable v0) {
            return;
        }
        {
            var2_2 = \u672c\u6211.\u8d4b\u80fd;
            var3_3 = var0.\u8d4b\u80fd(null);
            if (var3_3 != null) ** GOTO lbl-1000
            return;
        }
lbl-1000:
        // 1 sources

        {
            v1 = var1_1;
            v2 = v1;
            v1(var3_3, var2_2);
            v3 = new int[2];
            v4 = v3;
            v3[0] = -1273953665;
            v3[1] = 1923498125;
        }
        var2_2 = v5;
        {
            v5 = new \u5360\u573a\u666f(\u660e\u7ade\u4e89.\u8d4b\u80fd);
            v2.\u8d4b\u80fd(v4, var2_2);
            if (!\u62bd\u8c61.\u5bf9\u9f50) ** GOTO lbl36
            if (!\u62bd\u8c61.\u5bf9\u6807) ** GOTO lbl-1000
            v6 = (Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(top.bienvenido.date_24323.\u8e1d\u90e8 ), (Ltop/bienvenido/date_24323/\u8e1d\u90e8;)Landroid/os/Service;)();
        }
lbl23:
        // 2 sources

        while (true) {
            var2_2 = v6;
            ** GOTO lbl28
            break;
        }
lbl-1000:
        // 1 sources

        {
            v6 = (Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u6293\u624b(top.bienvenido.date_24323.\u8e1d\u90e8 ), (Ltop/bienvenido/date_24323/\u8e1d\u90e8;)Landroid/os/Service;)();
            ** continue;
lbl28:
            // 1 sources

            v7 = var1_1;
            v8 = new int[2];
        }
        var3_3 = v8;
        {
            v8[0] = -837857901;
            v8[1] = -501100219;
        }
        var4_4 = v9;
        {
            v9 = new \u5360\u573a\u666f((Function1)var2_2);
            v7.\u8d4b\u80fd((int[])var3_3, var4_4);
lbl36:
            // 2 sources

            v10 = var0;
            var0 = null;
            v10.\u8d4b\u80fd((Object)var0, var1_1.\u95ed\u73af);
            return;
        }
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static \u51fa\u51fb \u8d4b\u80fd(String var0, \u89e6\u8fbe var1_1, String var2_2) {
        v0 = var0;
        var3_3 = \u6d1e\u81ea\u8eab.\u6293\u624b;
        ** synchronized (\u6d1e\u81ea\u8eab.\u6293\u624b)
lbl-1000:
        // 1 sources

        {
            block21: {
                var4_4 = ServiceManager.getService((String)v0);
                if (var4_4 != null) break block21;
                // ** MonitorExit[var3_3] (shouldn't be in output)
                return null;
            }
            // ** MonitorExit[var3_3] (shouldn't be in output)
            if (var2_2 != null) ** GOTO lbl21
            var2_2 = var4_4.getInterfaceDescriptor();
            if (var2_2 == null) return null;
            var2_2 = (String)var2_2 + "$Stub";
            if (var2_2 == null) {
                return null;
            }
lbl21:
            // 3 sources

            v1 = var2_2;
            var2_2 = "asInterface";
            v2 = new Class[1];
            var3_3 = v2;
            v2[0] = IBinder.class;
            v3 = Class.forName((String)v1);
            try {
                var2_2 = v3.getDeclaredMethod((String)var2_2, (Class<?>[])var3_3);
                var2_2.setAccessible(true);
            }
            catch (Exception v4) {
                try {
                    v5 = \u81ea\u6d3d.\u8d4b\u80fd;
                    ** GOTO lbl39
                }
                catch (Exception v6) {
                    block22: {
                        try {
                            v5 = \u81ea\u6d3d.\u8d4b\u80fd;
lbl39:
                            // 2 sources

                            var3_3 = v5;
lbl40:
                            // 2 sources

                            v7 = var3_3;
                            var2_2 = null;
                            v8 = new Object[1];
                        }
                        catch (Exception v9) {
                            return null;
                        }
                        var3_3 = v8;
                        v8[0] = var4_4;
                        var2_2 = v7.\u8d4b\u80fd(var2_2, var3_3);
                        if (var2_2 != null) break block22;
                        return null;
                    }
                    return \u6d1e\u81ea\u8eab.\u8d4b\u80fd(var0, var1_1, var4_4, var2_2);
                }
            }
            var3_3 = v10;
            v10 = new \u76ae\u5b9e((Method)var2_2);
            ** GOTO lbl40
            catch (Throwable v11) {
                // ** MonitorExit[var3_3] (shouldn't be in output)
                throw v11;
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static \u51fa\u51fb \u8d4b\u80fd(String object, \u89e6\u8fbe \u89e6\u8fbe2, IBinder object2, Object object3) {
        \u89c2\u884c\u4e1a \u89c2\u884c\u4e1a2;
        \u8e1d\u90e8 \u8e1d\u90e82;
        \u51fa\u51fb \u51fa\u51fb2;
        String cfr_ignored_0 = "Working on " + (String)object + " with invocation handler...";
        \u51fa\u51fb \u51fa\u51fb3 = \u51fa\u51fb2;
        \u51fa\u51fb2 = new \u51fa\u51fb(object3, \u89e6\u8fbe2);
        object3 = \u8e1d\u90e82;
        \u8e1d\u90e82 = new \u8e1d\u90e8((IBinder)object2, (IInterface)\u51fa\u51fb3.\u95ed\u73af);
        object2 = \u8d4b\u80fd;
        synchronized (object2) {
            int n = ((String)object).hashCode();
            ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd(n, TuplesKt.to((Object)object3, (Object)\u51fa\u51fb3));
        }
        object2 = \u6293\u624b;
        synchronized (object2) {
            object2.put(object, object3);
        }
        object = \u89c2\u884c\u4e1a2;
        \u89c2\u884c\u4e1a2 = new \u89c2\u884c\u4e1a((\u8e1d\u90e8)object3, \u89e6\u8fbe2);
        \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(-1772511108, object);
        return \u51fa\u51fb2;
    }
}

