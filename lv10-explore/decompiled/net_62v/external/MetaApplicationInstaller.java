/*
 * Decompiled with CFR 0.152.
 */
package net_62v.external;

import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class MetaApplicationInstaller {
    public static int cloneApp(String string, String string2) {
        \u4e0b\u6e38 \u4e0b\u6e382 = \u4e0b\u6e38.\u843d\u5730;
        int n = ((\u94f8\u9020)\u4e0b\u6e382.\u8d4b\u80fd()).\u8d4b\u80fd(string, 2);
        ((\u94f8\u9020)\u4e0b\u6e382.\u8d4b\u80fd()).\u7ed9\u5230(string, string2);
        return n;
    }

    public static int cloneApp(String string) {
        return MetaApplicationInstaller.cloneApp(string, "0");
    }

    public static int installAppByPath(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(string, 0);
    }

    public static int installAppByPathAndMove(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(string, 3);
    }

    public static int installAppsByPath(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(string, 1);
    }

    public static int installAppsByPathAndMove(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8d4b\u80fd(string, 4);
    }

    public static String convertResultToString(int n) {
        return "Not Support.";
    }
}

