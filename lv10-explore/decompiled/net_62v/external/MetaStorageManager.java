/*
 * Decompiled with CFR 0.152.
 */
package net_62v.external;

import java.io.File;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u798f\u62a5;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class MetaStorageManager {
    public static File obtainAppDataDir(String string, String string2) {
        return \u6253\u78e8.\u8d4b\u80fd(\u798f\u62a5.\u8d4b\u80fd, string, string2);
    }

    public static File obtainAppDataDir(String string, int n) {
        return MetaStorageManager.obtainAppDataDir(string, String.valueOf(n));
    }

    public static String obtainAppExternalStorageDir(String string) {
        return ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u8fed\u4ee3(string);
    }

    public static void setExternalRootDirectory(String string) {
        ((\u94f8\u9020)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd()).\u540c\u6b65(string);
    }

    public static void addExternalRedirectRules(String string, String string2) {
    }
}

