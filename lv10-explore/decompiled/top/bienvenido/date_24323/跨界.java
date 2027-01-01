/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.UiModeManager
 *  android.app.WallpaperManager
 *  android.content.ComponentName
 *  android.media.AudioManager
 *  com.android.internal.net.VpnConfig
 */
package top.bienvenido.date_24323;

import android.app.UiModeManager;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.media.AudioManager;
import com.android.internal.net.VpnConfig;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5236\u9ad8\u70b9;
import top.bienvenido.date_24323.\u53ef\u7528\u6027;
import top.bienvenido.date_24323.\u5403\u900f;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6811\u7acb;
import top.bienvenido.date_24323.\u6b7b\u78d5;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7ea2\u6d77;
import top.bienvenido.date_24323.\u7eb5\u5411;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u8de8\u754c
extends \u96c6\u6210 {
    public static final \u8de8\u754c \u6293\u624b = new \u8de8\u754c();

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd() {
        Object object;
        \u8de8\u754c \u8de8\u754c2 = object14;
        Object object2 = \u672c\u6211.\u5e73\u53f0;
        \u8de8\u754c2.\u8d4b\u80fd = object2;
        \u6d1e\u81ea\u8eab.\u8d4b\u80fd("appwidget", (\u89e6\u8fbe)object2, null);
        \u8de8\u754c2.\u8d4b\u80fd = \u672c\u6211.\u4e2d\u53f0;
        \u8de8\u754c2.\u8d4b\u80fd("usb", "consumer_ir", "telecom", "lock_settings", "backup", "print", "launcherapps", "imms", "restrictions", "isms", "search", "media_router", "statusbar", "accessibility");
        Object object3 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("alarm", \u8de8\u754c2.\u8d4b\u80fd, null);
        if (object3 != null) {
            \u51fa\u51fb \u51fa\u51fb2 = object3;
            object3 = \u672c\u6211.\u54cd\u5e94;
            \u51fa\u51fb2.\u8d4b\u80fd.\u8d4b\u80fd(113762, object3);
        }
        if ((object3 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("audio", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            object3 = ((\u51fa\u51fb)object3).\u95ed\u73af;
            \u771f\u9999.\u8d4b\u80fd(AudioManager.class, "sService", object3);
        }
        if ((object3 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("autofill", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            Object object4 = object3;
            int[] nArray = new int[3];
            object3 = nArray;
            nArray[0] = 1850541012;
            nArray[1] = -860784333;
            nArray[2] = -464872500;
            ((\u51fa\u51fb)object4).\u8d4b\u80fd((int[])object3, (\u89e6\u8fbe)object2);
        }
        if ((object2 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("media.camera", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            \u5403\u900f \u5403\u900f2;
            Object object5 = object2;
            object2 = \u5403\u900f2;
            \u5403\u900f2 = new \u5403\u900f();
            ((\u51fa\u51fb)object5).\u8d4b\u80fd.\u8d4b\u80fd(-1581470752, object2);
        }
        if ((object2 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("connectivity", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            \u6b7b\u78d5 \u6b7b\u78d52;
            if (!\u62bd\u8c61.\u7ed9\u5230) {
                \u7eb5\u5411 \u7eb5\u54112;
                Object object6;
                try {
                    object6 = object2;
                }
                catch (Throwable throwable) {}
                object3 = \u7eb5\u54112;
                Class<VpnConfig> clazz = VpnConfig.class;
                \u5236\u9ad8\u70b9 \u5236\u9ad8\u70b92 = new \u5236\u9ad8\u70b9((Object)\u53ef\u7528\u6027.\u8d4b\u80fd);
                \u7eb5\u54112 = new \u7eb5\u5411(clazz, \u5236\u9ad8\u70b92, "top.bienvenido.mundo.manifest.MundoService$Companion$STUB");
                int n = -1710356229;
                ((\u51fa\u51fb)object6).\u8d4b\u80fd.\u8d4b\u80fd(n, object3);
            }
            object3 = \u6b7b\u78d52;
            \u6b7b\u78d52 = new \u6b7b\u78d5();
            ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(-713968189, object3);
            if (\u62bd\u8c61.\u6293\u624b) {
                \u6811\u7acb \u6811\u7acb2;
                Object object7 = object2;
                object2 = \u6811\u7acb2;
                \u6811\u7acb2 = new \u6811\u7acb();
                ((\u51fa\u51fb)object7).\u8d4b\u80fd.\u8d4b\u80fd(1483925501, object2);
            }
        }
        if ((object2 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("device_policy", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            \u79c1\u57df \u79c1\u57df2;
            ComponentName componentName;
            Object object8 = object2;
            object2 = componentName;
            componentName = new ComponentName(\u98ce\u53e3.\u6293\u624b, "main");
            object3 = \u79c1\u57df2;
            \u79c1\u57df2 = new \u79c1\u57df(object2);
            ((\u51fa\u51fb)object8).\u8d4b\u80fd.\u8d4b\u80fd(952007670, object3);
            ((\u51fa\u51fb)object8).\u8d4b\u80fd(new int[]{-1597971470, 613161899}, \u672c\u6211.\u7ed9\u5230);
        }
        if ((object2 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("location", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            \u8d77\u98de \u8d77\u98de2;
            \u7ea2\u6d77 \u7ea2\u6d772;
            \u7eb5\u5411 \u7eb5\u54113;
            block25: {
                \u7eb5\u5411 \u7eb5\u54114;
                \u7eb5\u5411 \u7eb5\u54115;
                Object object9;
                Object object10;
                try {
                    if (!\u62bd\u8c61.\u5bf9\u9f50) break block25;
                    Object object11 = object2;
                    object10 = object11;
                    object9 = object11;
                    object2 = "android.location.provider.ReverseGeocodeRequest";
                    object3 = "mCallingPackage";
                }
                catch (Exception exception) {}
                \u7eb5\u5411 \u7eb5\u54116 = \u7eb5\u54115;
                \u7eb5\u54115 = new \u7eb5\u5411(Class.forName((String)object2), new \u7ea2\u6d77(new \u8d77\u98de((String)object3)));
                int n = -1235628164;
                ((\u51fa\u51fb)object10).\u8d4b\u80fd.\u8d4b\u80fd(n, \u7eb5\u54116);
                object2 = "android.location.provider.ForwardGeocodeRequest";
                object3 = "mCallingPackage";
                \u7eb5\u54116 = \u7eb5\u54114;
                \u7eb5\u54114 = new \u7eb5\u5411(Class.forName((String)object2), new \u7ea2\u6d77(new \u8d77\u98de((String)object3)));
                int n2 = -1789232583;
                ((\u51fa\u51fb)object9).\u8d4b\u80fd.\u8d4b\u80fd(n2, \u7eb5\u54116);
            }
            Object object12 = object2;
            int[] nArray = new int[2];
            object2 = nArray;
            nArray[0] = 1102537717;
            nArray[1] = 250564640;
            object3 = "android.location.GeocoderParams";
            String string = "mPackageName";
            \u7eb5\u5411 \u7eb5\u54117 = \u7eb5\u54113;
            object3 = Class.forName((String)object3);
            \u7ea2\u6d77 \u7ea2\u6d773 = \u7ea2\u6d772;
            \u8d77\u98de \u8d77\u98de3 = \u8d77\u98de2;
            \u8d77\u98de2 = new \u8d77\u98de(string);
            \u7ea2\u6d772 = new \u7ea2\u6d77(\u8d77\u98de3);
            \u7eb5\u54113 = new \u7eb5\u5411((Class)object3, \u7ea2\u6d773);
            ((\u51fa\u51fb)object12).\u8d4b\u80fd((int[])object2, \u7eb5\u54117);
        }
        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("wallpaper", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null && (object3 = \u771f\u9999.\u4e2d\u53f0(WallpaperManager.class, "sGlobals")) != null) {
            object = ((\u51fa\u51fb)object).\u95ed\u73af;
            new \u8d77\u98de((String)"mService").\u6293\u624b.\u8d4b\u80fd(object3, object);
        }
        if ((object14 = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("uimode", ((\u96c6\u6210)object14).\u8d4b\u80fd, null)) != null) {
            if (\u62bd\u8c61.\u540c\u6b65 && (object = \u771f\u9999.\u8d4b\u80fd(UiModeManager.class, "sGlobals").\u8d4b\u80fd(null)) != null) {
                \u771f\u9999.\u8d4b\u80fd(object.getClass(), "mService").\u8d4b\u80fd(object, ((\u51fa\u51fb)object14).\u95ed\u73af);
            }
            Object object13 = object14;
            Object object14 = \u672c\u6211.\u7ed9\u5230;
            ((\u51fa\u51fb)object13).\u8d4b\u80fd.\u8d4b\u80fd(-1390053479, object14);
            ((\u51fa\u51fb)object13).\u8d4b\u80fd.\u8d4b\u80fd(1392133613, object14);
        }
    }
}

