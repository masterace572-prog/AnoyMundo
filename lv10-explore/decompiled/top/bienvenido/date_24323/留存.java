/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityThread
 *  kotlin.collections.ArraysKt
 */
package top.bienvenido.date_24323;

import android.app.ActivityThread;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import kotlin.collections.ArraysKt;
import top.bienvenido.date_24323.\u6c34\u4f4d;

public abstract class \u7559\u5b58 {
    public static final String[] \u8d4b\u80fd = new String[]{"com.rekoo.pubgm", "com.pubg.krmobile", "com.vng.pubgmobile", "com.pubg.imobile", "com.tencent.ig"};

    public static void \u8d4b\u80fd() {
        Object object;
        if (ArraysKt.contains((Object[])\u8d4b\u80fd, (Object)\u6c34\u4f4d.\u6293\u624b) && (object = ActivityThread.currentApplication()) != null && (object = object.getClassLoader()) != null) {
            Class<?> clazz = ((ClassLoader)object).loadClass("com.facebook.login.LoginBehavior");
            Field field = clazz.getDeclaredField("NATIVE_WITH_FALLBACK");
            ((AccessibleObject)field).setAccessible(true);
            object = field.get(null);
            Field field2 = clazz.getDeclaredField("allowsGetTokenAuth");
            ((AccessibleObject)field2).setAccessible(true);
            Boolean bl = Boolean.FALSE;
            field2.set(object, bl);
            Field field3 = clazz.getDeclaredField("allowsKatanaAuth");
            ((AccessibleObject)field3).setAccessible(true);
            field3.set(object, bl);
            Field field4 = clazz.getDeclaredField("allowsFacebookLiteAuth");
            ((AccessibleObject)field4).setAccessible(true);
            field4.set(object, bl);
            Field field5 = clazz.getDeclaredField("allowsInstagramAppAuth");
            ((AccessibleObject)field5).setAccessible(true);
            field5.set(object, bl);
            return;
        }
    }
}

