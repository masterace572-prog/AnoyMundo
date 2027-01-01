/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Pair
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import kotlin.Pair;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u5782\u76f4;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u672c\u5206;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u91cd\u78c5;

public final class \u771f\u9999 {
    public static /* synthetic */ \u81ea\u6d3d \u6293\u624b(Class clazz, String string) {
        return \u771f\u9999.\u8d4b\u80fd(clazz, string, \u4e0b\u6c89.\u6293\u624b);
    }

    public static \u81ea\u6d3d \u8d4b\u80fd(String string, String string2) {
        try {
            return \u771f\u9999.\u8d4b\u80fd(Class.forName(string), string2);
        }
        catch (Exception exception) {
            return \u81ea\u6d3d.\u8d4b\u80fd;
        }
    }

    public static \u81ea\u6d3d \u8d4b\u80fd(Class clazz, String string) {
        try {
            Field field = clazz.getDeclaredField(string);
            ((AccessibleObject)field).setAccessible(true);
            return \u771f\u9999.\u8d4b\u80fd(field);
        }
        catch (Exception exception) {
            return \u81ea\u6d3d.\u8d4b\u80fd;
        }
    }

    public static void \u8d4b\u80fd(Class clazz, String string, Object object) {
        try {
            \u771f\u9999.\u8d4b\u80fd(clazz, string).\u8d4b\u80fd((Object)null, object);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static Object \u4e2d\u53f0(Class clazz, String string) {
        try {
            return \u771f\u9999.\u8d4b\u80fd(clazz, string).\u8d4b\u80fd(null);
        }
        catch (Exception exception) {
            return null;
        }
    }

    public static Object \u6293\u624b(String string, String string2) {
        try {
            return \u771f\u9999.\u8d4b\u80fd(string, string2).\u8d4b\u80fd(null);
        }
        catch (Exception exception) {
            return null;
        }
    }

    public static \u81ea\u6d3d \u8d4b\u80fd(Class genericDeclaration, String string, Class[] classArray) {
        try {
            genericDeclaration = genericDeclaration.getDeclaredMethod(string, classArray);
        }
        catch (Exception exception) {
            return \u81ea\u6d3d.\u8d4b\u80fd;
        }
        ((Method)genericDeclaration).setAccessible(true);
        return new \u76ae\u5b9e((Method)genericDeclaration);
    }

    public static \u81ea\u6d3d \u8d4b\u80fd(Field field) {
        if ((field.getModifiers() & 8) != 0 || field.getType().isPrimitive()) {
            Function1 function1 = \u62a4\u57ce\u6cb3.\u4e2d\u53f0;
            if (function1 != null && (field.getModifiers() & 0x18) == 24) {
                if (field.getType().isPrimitive()) {
                    return \u81ea\u6d3d.\u8d4b\u80fd;
                }
                field = (Pair)function1.invoke((Object)field);
                return new \u672c\u5206((Pair)field);
            }
            return new \u91cd\u78c5(field);
        }
        long l = \u62a4\u57ce\u6cb3.\u6293\u624b.objectFieldOffset(field);
        return new \u5782\u76f4(l);
    }
}

