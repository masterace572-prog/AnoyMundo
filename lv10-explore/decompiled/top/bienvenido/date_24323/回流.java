/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.Notification
 *  android.app.NotificationChannel
 *  android.provider.Settings$System
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.app.Notification;
import android.app.NotificationChannel;
import android.provider.Settings;
import java.util.ArrayList;
import java.util.List;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u5206\u53d1;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u56de\u6d41 {
    public static final \u8d77\u98de \u8d4b\u80fd = new \u8d77\u98de("mId");
    public static final \u8d77\u98de \u6293\u624b = new \u8d77\u98de("mType");
    public static final \u8d77\u98de \u4e2d\u53f0 = new \u8d77\u98de("mObj1");
    public static final \u8d77\u98de \u95ed\u73af = new \u8d77\u98de("mString1");
    public static final \u8d77\u98de \u843d\u5730 = new \u8d77\u98de("mInt1");
    public static final \u8d77\u98de \u6f0f\u6597 = new \u8d77\u98de("mChannelId");

    public static void \u8d4b\u80fd(NotificationChannel notificationChannel, String string) {
        block9: {
            String string2;
            \u8d77\u98de \u8d77\u98de2;
            block10: {
                if (!StringsKt.startsWith$default((String)notificationChannel.getId(), (String)\u5206\u53d1.\u8d4b\u80fd(string), (boolean)false, (int)2, null)) break block9;
                NotificationChannel notificationChannel2 = notificationChannel;
                \u8d77\u98de2 = \u8d4b\u80fd;
                string2 = notificationChannel2.getId();
                try {
                    string = \u5206\u53d1.\u8d4b\u80fd(string);
                }
                catch (Exception exception) {}
                if (!StringsKt.startsWith$default((String)string2, (String)string, (boolean)false, (int)2, null)) break block10;
                string2 = string2.substring(string.length());
            }
            try {
                \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd((Object)notificationChannel, (Object)string2);
            }
            catch (Exception exception) {}
        }
    }

    public static void \u8d4b\u80fd(List object, String string) {
        block5: {
            new ArrayList();
            try {
                object = object.iterator();
            }
            catch (Exception exception) {}
            while (true) {
                if (!object.hasNext()) break block5;
                break;
            }
            {
                \u56de\u6d41.\u8d4b\u80fd((NotificationChannel)object.next(), string);
                continue;
            }
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(Notification var0, String var1_1) {
        try {
            if (!\u62bd\u8c61.\u843d\u5730) ** GOTO lbl17
            var2_2 = var0.getChannelId();
            if (var2_2 != null) {
            }
            ** GOTO lbl-1000
        }
        catch (Exception v0) {
            return;
        }
        {
            if (var2_2.length() == 0) ** GOTO lbl-1000
            v1 = \u5206\u53d1.\u8d4b\u80fd(var1_1, var2_2);
        }
lbl11:
        // 2 sources

        while (true) {
            var1_1 = v1;
            ** GOTO lbl16
            break;
        }
lbl-1000:
        // 2 sources

        {
            v1 = \u5206\u53d1.\u8d4b\u80fd(var1_1, "default_channel");
            ** continue;
lbl16:
            // 1 sources

            \u56de\u6d41.\u6f0f\u6597.\u6293\u624b.\u8d4b\u80fd((Object)var0, (Object)var1_1);
lbl17:
            // 2 sources

            if (!\u6c34\u4f4d.\u6f0f\u6597) ** GOTO lbl29
            if (!\u62bd\u8c61.\u6293\u624b) ** GOTO lbl24
            var1_1 = var0.getSmallIcon();
            if (var1_1 == null) ** GOTO lbl22
        }
        {
            \u56de\u6d41.\u8d4b\u80fd(var1_1);
lbl22:
            // 2 sources

            if ((var1_1 = var0.getLargeIcon()) == null) ** GOTO lbl24
        }
        {
            \u56de\u6d41.\u8d4b\u80fd(var1_1);
lbl24:
            // 3 sources

            v2 = var0;
            v2.tickerView = null;
            v2.contentView = null;
            v2.bigContentView = null;
            v2.headsUpContentView = null;
lbl29:
            // 2 sources

            v3 = var0;
            v3.icon = 0x10D0000;
            v3.flags &= -3;
            if (v3.sound == null) return;
            var0.sound = Settings.System.DEFAULT_NOTIFICATION_URI;
            return;
        }
    }

    public static void \u8d4b\u80fd(Object object) {
        Object object2;
        \u8d77\u98de \u8d77\u98de2;
        try {
            \u8d77\u98de2 = \u6293\u624b;
            object2 = 2;
        }
        catch (Exception exception) {
            return;
        }
        \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(object, object2);
        \u8d77\u98de \u8d77\u98de3 = \u4e2d\u53f0;
        object2 = \u98ce\u53e3.\u8d4b\u80fd.getResources();
        \u8d77\u98de3.\u6293\u624b.\u8d4b\u80fd(object, object2);
        \u8d77\u98de \u8d77\u98de4 = \u95ed\u73af;
        object2 = \u98ce\u53e3.\u6293\u624b;
        \u8d77\u98de4.\u6293\u624b.\u8d4b\u80fd(object, object2);
        \u8d77\u98de \u8d77\u98de5 = \u843d\u5730;
        object2 = 0x10D0000;
        \u8d77\u98de5.\u6293\u624b.\u8d4b\u80fd(object, object2);
    }
}

