/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Build
 *  android.os.Build$VERSION
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.Build;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public abstract class \u62bd\u8c61 {
    public static final boolean \u8d4b\u80fd;
    public static final boolean \u6293\u624b;
    public static final boolean \u4e2d\u53f0;
    public static final boolean \u95ed\u73af;
    public static final boolean \u843d\u5730;
    public static final boolean \u6f0f\u6597;
    public static final boolean \u6c89\u6dc0;
    public static final boolean \u7ed9\u5230;
    public static final boolean \u5e73\u53f0;
    public static final boolean \u54cd\u5e94;
    public static final boolean \u540c\u6b65;
    public static final boolean \u5bf9\u9f50;
    public static final boolean \u5bf9\u6807;
    public static final boolean \u8fed\u4ee3;
    public static final boolean \u4f18\u5316;
    public static final boolean \u8ddf\u8fdb;
    public static final boolean \u5347\u7ea7;
    public static final boolean \u4ea4\u4ed8;

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final boolean \u8d4b\u80fd(\u81ea\u6d3d object, String string) {
        boolean bl;
        block5: {
            Object[] objectArray;
            \u81ea\u6d3d \u81ea\u6d3d2 = object;
            object = null;
            try {
                objectArray = new Object[2];
            }
            catch (Exception exception) {
                return false;
            }
            Object[] objectArray2 = objectArray;
            {
                objectArray[0] = string;
                objectArray[1] = "";
                object = \u81ea\u6d3d2.\u8d4b\u80fd(object, objectArray2);
                object = object != null ? object.toString() : null;
            }
            {
                if (object == null || ((String)object).length() == 0) break block5;
                bl = false;
                return bl ^ true;
            }
        }
        bl = true;
        return bl ^ true;
    }

    static {
        \u76ae\u5b9e \u76ae\u5b9e2;
        int n = Build.VERSION.SDK_INT;
        \u8d4b\u80fd = n >= 22;
        \u6293\u624b = n >= 23;
        \u4e2d\u53f0 = n >= 24;
        \u95ed\u73af = n >= 25;
        boolean bl = n >= 26;
        \u843d\u5730 = bl;
        \u6f0f\u6597 = n >= 28;
        \u6c89\u6dc0 = n >= 29;
        \u7ed9\u5230 = n >= 30;
        \u5e73\u53f0 = n >= 31;
        \u54cd\u5e94 = n >= 33;
        \u540c\u6b65 = n >= 34;
        \u5bf9\u9f50 = n >= 35;
        \u5bf9\u6807 = n >= 36;
        \u8fed\u4ee3 = n >= 37;
        Object object = Build.TYPE;
        if (!Intrinsics.areEqual((Object)"eng", (Object)object)) {
            Intrinsics.areEqual((Object)"userdebug", (Object)object);
        }
        object = "get";
        Class[] classArray = new Class[2];
        Object object2 = classArray;
        classArray[0] = String.class;
        classArray[1] = String.class;
        Class<?> clazz = Class.forName("android.os.SystemProperties");
        object = clazz.getDeclaredMethod((String)object, (Class<?>)object2);
        ((Method)object).setAccessible(true);
        object2 = \u76ae\u5b9e2;
        try {
            \u76ae\u5b9e2 = new \u76ae\u5b9e((Method)object);
        }
        catch (Exception exception) {
            try {
                object2 = \u81ea\u6d3d.\u8d4b\u80fd;
            }
            catch (Exception exception2) {
                object2 = \u81ea\u6d3d.\u8d4b\u80fd;
            }
        }
        object = arg_0 -> \u62bd\u8c61.\u8d4b\u80fd((\u81ea\u6d3d)object2, arg_0);
        \u4f18\u5316 = ((Boolean)object.invoke((Object)"ro.build.version.oplusrom")).booleanValue() || ((Boolean)object.invoke((Object)"oplus.device.firstboot")).booleanValue();
        bl = bl && (Boolean)object.invoke((Object)"ro.huawei.build.version.security_patch") != false;
        \u4ea4\u4ed8 = bl;
        boolean bl2 = (Boolean)object.invoke((Object)"ro.build.version.magic");
        boolean bl3 = \u8ddf\u8fdb = bl2 && !bl;
        \u5347\u7ea7 = bl2 || bl || ((Boolean)object.invoke((Object)"ro.build.version.emui")).booleanValue();
    }
}

