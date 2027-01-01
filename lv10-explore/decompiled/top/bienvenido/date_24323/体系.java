/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.PackageManager
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import java.io.Serializable;
import java.lang.reflect.Proxy;
import kotlin.Unit;
import top.bienvenido.date_24323.\u780d\u4e00\u5200;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.initialize.MNative;

public abstract class \u4f53\u7cfb {
    public static final ApplicationInfo \u4e2d\u53f0(PackageManager packageManager) {
        return packageManager.getApplicationInfo(\u98ce\u53e3.\u6293\u624b, 128);
    }

    public static final int \u8d4b\u80fd(PackageManager packageManager) {
        return packageManager.getComponentEnabledSetting(new ComponentName(\u98ce\u53e3.\u6293\u624b, "top.bienvenido.mundo.FBLoginAbility"));
    }

    public static final Unit \u6293\u624b(PackageManager packageManager) {
        packageManager.setComponentEnabledSetting(new ComponentName(\u98ce\u53e3.\u6293\u624b, "top.bienvenido.mundo.FBLoginAbility"), 1, 1);
        return Unit.INSTANCE;
    }

    public static final void \u4e2d\u53f0() {
        \u4f53\u7cfb.\u843d\u5730();
        \u4f53\u7cfb.\u95ed\u73af();
    }

    public static final void \u4e2d\u53f0(String string) {
        \u4f53\u7cfb.\u8d4b\u80fd(string, 0);
    }

    public static void \u6293\u624b() {
        new Thread(\u4f53\u7cfb::\u4e2d\u53f0).start();
    }

    public static void \u6293\u624b(String string) {
        new Thread(() -> \u4f53\u7cfb.\u4e2d\u53f0(string)).start();
    }

    public static String \u8d4b\u80fd(String object) {
        block4: {
            block3: {
                try {
                    object = MNative.\u8d4b\u80fd(15701, (Serializable)object);
                    if (object == null) break block3;
                }
                catch (Throwable throwable) {
                    break block4;
                }
                return object.toString();
            }
            return null;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u843d\u5730() {
        Object object;
        block8: {
            block7: {
                try {
                    // empty try
                }
                catch (Throwable throwable) {
                    return;
                }
                object = (ApplicationInfo)\u98ce\u53e3.\u8d4b\u80fd(\u4f53\u7cfb::\u4e2d\u53f0);
                if (object != null) break block7;
                return;
            }
            object = object.metaData;
            if (object == null) break block8;
            object = object.getString("MUNDO_APP_KEY", "");
        }
        object = null;
        if (object == null) return;
        if (object.length() == 0) {
            return;
        }
        \u4f53\u7cfb.\u8d4b\u80fd((String)object, 0);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u95ed\u73af() {
        try {
            // empty try
        }
        catch (Throwable throwable) {}
        Integer n = (Integer)\u98ce\u53e3.\u8d4b\u80fd(\u4f53\u7cfb::\u8d4b\u80fd);
        if (n == null) return;
        int n2 = n;
        if (n2 != 0 && n2 != 2 && n2 != 3 && n2 != 4) {
            return;
        }
        try {
            \u98ce\u53e3.\u8d4b\u80fd(\u4f53\u7cfb::\u6293\u624b);
        }
        finally {
            return;
        }
    }

    public static boolean \u8d4b\u80fd() {
        Object object;
        block3: {
            try {
                object = MNative.\u8d4b\u80fd(15699, null);
                if (object != null) break block3;
                return false;
            }
            catch (Throwable throwable) {
                return false;
            }
        }
        return Boolean.parseBoolean(object.toString());
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean \u8d4b\u80fd(String string, int n) {
        Object object;
        int n2;
        block10: {
            block9: {
                if (n > 2) return false;
                try {
                    if (string.length() != 0) break block9;
                    return false;
                }
                catch (Throwable throwable) {
                    return false;
                }
            }
            n2 = 15698;
            // empty try
            object = \u780d\u4e00\u5200.\u8d4b\u80fd(\u98ce\u53e3.\u8d4b\u80fd);
            if (object instanceof Proxy) {
                object = "";
                break block10;
            }
            if (object == null) {
                return true;
            }
            object = string;
        }
        MNative.\u8d4b\u80fd(n2, (Serializable)object);
        if (\u4f53\u7cfb.\u8d4b\u80fd()) return true;
        return \u4f53\u7cfb.\u8d4b\u80fd(string, n + 1);
    }

    public static Object \u95ed\u73af(String string) {
        try {
            return MNative.\u8d4b\u80fd(15706, (Serializable)((Object)string));
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}

