/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityThread$ApplicationThread
 *  android.app.Application
 *  android.app.LoadedApk
 *  android.content.BroadcastReceiver
 *  android.content.BroadcastReceiver$PendingResult
 *  android.content.ComponentName
 *  android.content.Context
 *  android.content.IIntentReceiver
 *  android.content.IIntentReceiver$Stub
 *  android.content.Intent
 *  android.os.Bundle
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.app.ActivityThread;
import android.app.Application;
import android.app.LoadedApk;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.IIntentReceiver;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import java.lang.reflect.Constructor;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u6a2a\u5411 {
    public static final \u81ea\u6d3d \u8d4b\u80fd = \u771f\u9999.\u8d4b\u80fd(BroadcastReceiver.class, "mPendingResult");
    public static final Object \u6293\u624b;

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(IBinder iBinder, Intent intent) {
        block7: {
            try {
                // empty try
            }
            catch (Throwable throwable) {
                return;
            }
            if (!\u62bd\u8c61.\u540c\u6b65) break block7;
            \u6bb5\u4f4d.\u6293\u624b.getClass();
            ActivityThread.ApplicationThread applicationThread = \u6bb5\u4f4d.\u4e2d\u53f0.getApplicationThread();
            IIntentReceiver iIntentReceiver = IIntentReceiver.Stub.asInterface((IBinder)iBinder);
            Intent intent2 = intent;
            int n = -1;
            String string = null;
            intent = Bundle.EMPTY;
            boolean bl = false;
            boolean bl2 = false;
            boolean bl3 = true;
            int n2 = \u98ce\u53e3.\u95ed\u73af;
            applicationThread.scheduleRegisteredReceiver(iIntentReceiver, intent2, n, string, (Bundle)intent, bl, bl2, bl3, n2, 20, -1, null);
            return;
        }
        IIntentReceiver iIntentReceiver = IIntentReceiver.Stub.asInterface((IBinder)iBinder);
        Intent intent3 = intent;
        int n = -1;
        String string = null;
        intent = Bundle.EMPTY;
        boolean bl = false;
        boolean bl4 = false;
        int n3 = \u98ce\u53e3.\u4e2d\u53f0;
        iIntentReceiver.performReceive(intent3, n, string, (Bundle)intent, bl, bl4, n3);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(LoadedApk loadedApk, Intent intent, String string) {
        BroadcastReceiver broadcastReceiver;
        Context context;
        Object object;
        block6: {
            try {
                \u6bb5\u4f4d.\u6293\u624b.getClass();
            }
            catch (Throwable throwable) {
                return;
            }
            \u81ea\u6d3d \u81ea\u6d3d2 = \u6bb5\u4f4d.\u5bf9\u9f50;
            LoadedApk loadedApk2 = loadedApk;
            object = \u6bb5\u4f4d.\u4e2d\u53f0.getInstrumentation();
            Context context2 = new Object[2];
            context = context2;
            context2[0] = Boolean.FALSE;
            context2[1] = object;
            Application application = (Application)\u81ea\u6d3d2.\u8d4b\u80fd((Object)loadedApk2, (Object[])context);
            Intent intent2 = intent;
            object = loadedApk.getClassLoader();
            intent2.setExtrasClassLoader((ClassLoader)object);
            context = application.getBaseContext();
            if (!\u62bd\u8c61.\u6f0f\u6597) break block6;
            broadcastReceiver = loadedApk.getAppFactory().instantiateReceiver((ClassLoader)object, string, intent);
        }
        Constructor<?> constructor = ((ClassLoader)object).loadClass(string).getDeclaredConstructor(\u4e0b\u6c89.\u6293\u624b);
        constructor.setAccessible(true);
        broadcastReceiver = (BroadcastReceiver)constructor.newInstance(\u4e0b\u6c89.\u4e2d\u53f0);
        loadedApk = broadcastReceiver;
        \u8d4b\u80fd.\u8d4b\u80fd((Object)loadedApk, \u6293\u624b);
        loadedApk.onReceive(context, intent);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b(Intent intent, String string) {
        try {
            if (!\u6c34\u4f4d.\u8d4b\u80fd) {
                return;
            }
            if (intent.getComponent() == null) {
                intent.setComponent(new ComponentName(\u6c34\u4f4d.\u6293\u624b, string));
            }
        }
        catch (Exception exception) {
            return;
        }
        {
            \u6bb5\u4f4d.\u6293\u624b.getClass();
        }
        {
            \u6bb5\u4f4d.\u95ed\u73af.post(() -> \u6a2a\u5411.\u8d4b\u80fd((LoadedApk)\u6bb5\u4f4d.\u5347\u7ea7.invoke(), intent, string));
        }
    }

    static {
        Object object = \u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(BroadcastReceiver.PendingResult.class);
        String string = "mInitialStickyHint";
        Boolean bl = Boolean.TRUE;
        try {
            new \u8d77\u98de((String)string).\u6293\u624b.\u8d4b\u80fd(object, (Object)bl);
        }
        catch (Exception exception) {
            object = null;
        }
        \u6293\u624b = object;
    }

    public static void \u8d4b\u80fd(IBinder iBinder, Intent intent) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u6a2a\u5411.\u6293\u624b(iBinder, intent));
    }

    public static void \u8d4b\u80fd(Intent intent, String string) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u6a2a\u5411.\u6293\u624b(intent, string));
    }
}

