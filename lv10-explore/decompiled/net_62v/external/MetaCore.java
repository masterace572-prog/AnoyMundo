/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  kotlin.Pair
 */
package net_62v.external;

import android.content.Context;
import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.util.Objects;
import kotlin.Pair;
import net_62v.external.IMundoProcessCallback;
import net_62v.external.MetaActivityManager;
import net_62v.external.MetaPackageManager;
import net_62v.external.\u6293\u624b;
import net_62v.external.\u8d4b\u80fd;
import top.bienvenido.date_24323.\u5168\u57df;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u7ec4\u5c40;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class MetaCore {
    public static Context getHostContext() {
        return \u98ce\u53e3.\u8d4b\u80fd;
    }

    public static void attachMetaBase(Context context) {
        MetaActivityManager.initialize(context);
    }

    public static void registerCoreCallback(Runnable runnable) {
        new Thread(() -> {
            try {
                MetaPackageManager.waitForBackgroundScanner();
                runnable.run();
                return;
            }
            catch (Exception exception) {
                return;
            }
        }).start();
    }

    public static void setProcessLifecycleCallback(IMundoProcessCallback object) {
        if (object == null) {
            object = null;
        } else {
            \u8d4b\u80fd \u8d4b\u80fd2;
            \u8d4b\u80fd \u8d4b\u80fd3 = \u8d4b\u80fd2;
            \u8d4b\u80fd2 = new \u8d4b\u80fd((IMundoProcessCallback)object);
            object = \u8d4b\u80fd3;
        }
        \u7ec4\u5c40.\u8d4b\u80fd = object;
    }

    public static InvocationHandler addServiceInterpreter(String object, String string, InvocationHandler invocationHandler) {
        \u6293\u624b \u6293\u624b2;
        if ((object = (object = (Pair)\u6d1e\u81ea\u8eab.\u8d4b\u80fd.\u8d4b\u80fd(((String)object).hashCode())) != null ? (\u51fa\u51fb)object.getSecond() : null) == null) {
            return null;
        }
        \u89e6\u8fbe \u89e6\u8fbe2 = (\u89e6\u8fbe)((\u51fa\u51fb)object).\u8d4b\u80fd.\u8d4b\u80fd(string.hashCode());
        if (\u89e6\u8fbe2 == null) {
            \u89e6\u8fbe2 = ((\u51fa\u51fb)object).\u4e2d\u53f0;
        }
        \u89e6\u8fbe \u89e6\u8fbe3 = \u89e6\u8fbe2;
        Object object2 = object;
        object = \u6293\u624b2;
        \u6293\u624b2 = new \u6293\u624b(invocationHandler);
        int n = string.hashCode();
        ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(n, object);
        Objects.requireNonNull(\u89e6\u8fbe3);
        return \u89e6\u8fbe3::\u8d4b\u80fd;
    }

    public static void enableCrashReport() {
        \u5168\u57df.\u8d4b\u80fd();
    }

    public static File[] obtainAllCrashLogs() {
        File file = \u6253\u78e8.\u8d4b\u80fd(\u98ce\u53e3.\u8d4b\u80fd.getCacheDir(), "mundo_crash");
        file.mkdirs();
        File[] fileArray = file.listFiles();
        if (fileArray == null) {
            return new File[0];
        }
        return fileArray;
    }

    public static void clearAllCrashLogFiles() {
        File file = \u6253\u78e8.\u8d4b\u80fd(\u98ce\u53e3.\u8d4b\u80fd.getCacheDir(), "mundo_crash");
        file.mkdirs();
        File[] fileArray = file.listFiles();
        if (fileArray != null) {
            int n = fileArray.length;
            for (int i = 0; i < n; ++i) {
                fileArray[i].delete();
            }
        }
    }
}

