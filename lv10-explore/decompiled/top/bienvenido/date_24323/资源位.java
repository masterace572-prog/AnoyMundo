/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public abstract class \u8d44\u6e90\u4f4d {
    public static final Object \u8d4b\u80fd;
    public static final \u81ea\u6d3d \u6293\u624b;
    public static final \u81ea\u6d3d \u4e2d\u53f0;
    public static final \u81ea\u6d3d \u95ed\u73af;
    public static final \u81ea\u6d3d \u843d\u5730;

    static {
        \u81ea\u6d3d \u81ea\u6d3d2;
        \u81ea\u6d3d \u81ea\u6d3d3;
        Class[] classArray;
        Class<?> clazz = Class.forName("dalvik.system.VMRuntime");
        \u8d4b\u80fd = \u771f\u9999.\u6293\u624b(clazz, "getRuntime").\u8d4b\u80fd((Object)null, new Object[0]);
        if (\u62bd\u8c61.\u6f0f\u6597) {
            Class[] classArray2 = new Class[1];
            classArray = classArray2;
            classArray2[0] = String.class;
            \u81ea\u6d3d3 = \u771f\u9999.\u8d4b\u80fd(clazz, "setProcessPackageName", classArray);
        } else {
            \u81ea\u6d3d3 = \u81ea\u6d3d.\u8d4b\u80fd;
        }
        \u6293\u624b = \u81ea\u6d3d3;
        Class[] classArray3 = new Class[1];
        classArray = classArray3;
        classArray3[0] = Integer.TYPE;
        \u4e2d\u53f0 = \u771f\u9999.\u8d4b\u80fd(clazz, "setTargetSdkVersion", classArray);
        if (\u62bd\u8c61.\u6c89\u6dc0) {
            Class[] classArray4 = new Class[1];
            classArray = classArray4;
            classArray4[0] = String.class;
            \u81ea\u6d3d2 = \u771f\u9999.\u8d4b\u80fd(clazz, "setProcessDataDirectory", classArray);
        } else {
            \u81ea\u6d3d2 = \u81ea\u6d3d.\u8d4b\u80fd;
        }
        \u95ed\u73af = \u81ea\u6d3d2;
        \u843d\u5730 = !\u62bd\u8c61.\u6293\u624b ? \u771f\u9999.\u6293\u624b(clazz, "is64Bit") : \u81ea\u6d3d.\u8d4b\u80fd;
    }
}

