/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.mundo.common.reflection.MundoReflectionStub$Class;
import top.bienvenido.mundo.common.reflection.MundoReflectionStub$Executable;
import top.bienvenido.mundo.common.reflection.MundoReflectionStub$InvokeStub;
import top.bienvenido.mundo.common.reflection.MundoReflectionStub$MethodHandle;
import top.bienvenido.mundo.common.reflection.MundoReflectionStub$NeverCall;

public final class \u8d85\u6211 {
    public final long \u8d4b\u80fd;
    public final long \u6293\u624b;
    public final int \u4e2d\u53f0;
    public final Method \u95ed\u73af;
    public final long \u843d\u5730;

    public \u8d85\u6211(Class clazz) {
        long l;
        Class[] classArray = \u62a4\u57ce\u6cb3.\u6293\u624b;
        this.\u8d4b\u80fd = classArray.objectFieldOffset(MundoReflectionStub.Executable.class.getDeclaredField("artMethod"));
        long l2 = classArray.objectFieldOffset(MundoReflectionStub.MethodHandle.class.getDeclaredField("artFieldOrMethod"));
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        Class[] classArray2 = \u4e0b\u6c89.\u6293\u624b;
        Method method = MundoReflectionStub.NeverCall.class.getDeclaredMethod("a", classArray2);
        method.setAccessible(true);
        long l3 = \u62a4\u57ce\u6cb3.\u6293\u624b.getLong(lookup.unreflect(method), l2);
        Class[] classArray3 = classArray;
        Class[] classArray4 = classArray;
        \u8d85\u6211 \u8d85\u62112 = this;
        MethodHandles.Lookup lookup2 = MethodHandles.lookup();
        Method method2 = MundoReflectionStub.NeverCall.class.getDeclaredMethod("b", classArray2);
        method2.setAccessible(true);
        \u8d85\u62112.\u6293\u624b = l = classArray.getLong(lookup2.unreflect(method2), l2) - l3;
        Class[] classArray5 = new Class[1];
        classArray = classArray5;
        classArray5[0] = Object[].class;
        Method method3 = MundoReflectionStub.InvokeStub.class.getDeclaredMethod("invoke", classArray);
        method3.setAccessible(true);
        \u8d85\u62112.\u95ed\u73af = method3;
        long l4 = classArray4.objectFieldOffset(MundoReflectionStub.Class.class.getDeclaredField("methods"));
        long l5 = classArray.getLong(clazz, l4);
        this.\u4e2d\u53f0 = classArray.getInt(l5);
        this.\u843d\u5730 = l3 - classArray3.getLong(MundoReflectionStub.NeverCall.class, l4) - l + l5;
    }
}

