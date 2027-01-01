/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Build$VERSION
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.Build;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import sun.misc.Unsafe;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u8d85\u6211;

public final class \u62a4\u57ce\u6cb3 {
    public static final \u62a4\u57ce\u6cb3 \u8d4b\u80fd;
    public static final Unsafe \u6293\u624b;
    public static final Function1 \u4e2d\u53f0;

    public static final Object \u8d4b\u80fd(Method object, Object objectArray, Class clazz, long l) {
        Method method = object;
        Object[] objectArray2 = objectArray;
        object = l;
        Object[] objectArray3 = new Object[2];
        objectArray = objectArray3;
        objectArray3[0] = clazz;
        objectArray3[1] = object;
        return method.invoke((Object)objectArray2, objectArray);
    }

    public static final Unit \u8d4b\u80fd(Method object, Object objectArray, Class clazz, long l, Object object2) {
        Method method = object;
        Object[] objectArray2 = objectArray;
        object = l;
        Object[] objectArray3 = new Object[3];
        objectArray = objectArray3;
        objectArray3[0] = clazz;
        objectArray3[1] = object;
        objectArray3[2] = object2;
        method.invoke((Object)objectArray2, objectArray);
        return Unit.INSTANCE;
    }

    public static final Pair \u8d4b\u80fd(Method object, Object object2, Method method, Method method2, Field field) {
        Object[] objectArray = object;
        Object[] objectArray2 = new Object[1];
        object = objectArray2;
        objectArray2[0] = field;
        long l = (Long)objectArray.invoke(object2, object);
        object = field.getDeclaringClass();
        return TuplesKt.to(() -> \u62a4\u57ce\u6cb3.\u8d4b\u80fd(method, object2, object, l), arg_0 -> \u62a4\u57ce\u6cb3.\u8d4b\u80fd(method2, object2, (Class)object, l, arg_0));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static {
        Function1 function1;
        block19: {
            Object object;
            block17: {
                int n;
                String[][] stringArrayArray;
                String string;
                String[] stringArray;
                block18: {
                    long l;
                    Object object2;
                    String[][] stringArrayArray2;
                    \u8d85\u6211 \u8d85\u62112;
                    \u8d4b\u80fd = new \u62a4\u57ce\u6cb3();
                    function1 = \u4e0b\u6c89.\u6293\u624b;
                    Method method = Unsafe.class.getDeclaredMethod("getUnsafe", (Class<?>)function1);
                    method.setAccessible(true);
                    function1 = \u4e0b\u6c89.\u4e2d\u53f0;
                    \u6293\u624b = (Unsafe)method.invoke(null, (Object[])function1);
                    if (Build.VERSION.SDK_INT < 28) break block17;
                    String[] stringArray2 = new String[1];
                    stringArray = stringArray2;
                    stringArray2[0] = "L";
                    object = \u8d85\u62112;
                    try {
                        string = null;
                        stringArrayArray = "getRuntime";
                        int n2 = new \u8d85\u6211(Class.forName((String)"dalvik.system.VMRuntime")).\u4e2d\u53f0;
                        for (n = 0; n < n2; ++n) {
                            stringArrayArray2 = stringArrayArray;
                            object2 = object;
                            l = ((\u8d85\u6211)object).\u843d\u5730;
                            l = (long)n * ((\u8d85\u6211)object).\u6293\u624b + l;
                        }
                    }
                    catch (Throwable throwable) {}
                    {
                        Object object3 = object;
                        Method method2 = ((\u8d85\u6211)object3).\u95ed\u73af;
                        long l2 = ((\u8d85\u6211)object3).\u8d4b\u80fd;
                        \u6293\u624b.putLong(method2, l2, l);
                        if (!Intrinsics.areEqual((Object)stringArrayArray2, (Object)((\u8d85\u6211)object2).\u95ed\u73af.getName())) continue;
                        function1 = ((\u8d85\u6211)object).\u95ed\u73af.invoke((Object)string, (Object[])function1);
                        break block18;
                    }
                    function1 = null;
                }
                Object object4 = object;
                string = "setHiddenApiExemptions";
                String[][] stringArrayArray3 = new String[1][];
                stringArrayArray = stringArrayArray3;
                stringArrayArray3[0] = stringArray;
                n = ((\u8d85\u6211)object4).\u4e2d\u53f0;
                break block17;
                for (int i = 0; i < n; ++i) {
                    long l = ((\u8d85\u6211)object).\u843d\u5730;
                    l = (long)i * ((\u8d85\u6211)object).\u6293\u624b + l;
                    {
                        Object object5 = object;
                        Method method = ((\u8d85\u6211)object5).\u95ed\u73af;
                        long l3 = ((\u8d85\u6211)object5).\u8d4b\u80fd;
                        \u6293\u624b.putLong(method, l3, l);
                        if (!Intrinsics.areEqual((Object)string, (Object)((\u8d85\u6211)object).\u95ed\u73af.getName())) continue;
                        ((\u8d85\u6211)object).\u95ed\u73af.invoke((Object)function1, (Object[])stringArrayArray);
                    }
                    break;
                }
            }
            try {
                if (Build.VERSION.SDK_INT < 36) break block19;
                Field field = Unsafe.class.getDeclaredField("theInternalUnsafe");
                ((AccessibleObject)field).setAccessible(true);
                function1 = field.get(null);
            }
            catch (Exception exception) {}
            Object object6 = function1.getClass();
            object = ((Class)object6).getDeclaredMethod("staticFieldOffset", Field.class);
            Object object7 = function1;
            Class<?> clazz = object6;
            Class<?> clazz2 = clazz;
            ((Method)object).setAccessible(true);
            function1 = Long.TYPE;
            Class[] classArray = new Class[3];
            object6 = Object.class;
            classArray[0] = object6;
            classArray[1] = function1;
            classArray[2] = object6;
            object6 = clazz.getDeclaredMethod("putReference", classArray);
            ((Method)object6).setAccessible(true);
            Method method = clazz2.getDeclaredMethod("getReference", new Class[]{Object.class, function1});
            method.setAccessible(true);
            function1 = arg_0 -> \u62a4\u57ce\u6cb3.\u8d4b\u80fd((Method)object, object7, method, (Method)object6, arg_0);
        }
        function1 = null;
        \u4e2d\u53f0 = function1;
    }
}

