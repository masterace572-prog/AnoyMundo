/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Process
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.os.Process;
import java.io.File;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u8d44\u6e90\u4f4d;
import top.bienvenido.date_24323.\u8f6c\u5316;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u89e6\u53ca {
    public static final boolean \u8d4b\u80fd;
    public static final File \u6293\u624b;

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static {
        boolean bl;
        block4: {
            boolean bl2;
            try {
                if (!\u62bd\u8c61.\u6293\u624b) {
                    bl2 = (Boolean)\u8d44\u6e90\u4f4d.\u843d\u5730.\u8d4b\u80fd(\u8d44\u6e90\u4f4d.\u8d4b\u80fd, new Object[0]);
                }
                bl2 = Process.is64Bit();
            }
            catch (Throwable throwable) {}
            bl = bl2;
            break block4;
            bl = true;
        }
        \u8d4b\u80fd = bl;
        \u6293\u624b = \u98ce\u53e3.\u8d4b\u80fd.getDir("interior", 0);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static File \u8d4b\u80fd(String fileArray) {
        File file;
        block7: {
            File file2;
            file = file2;
            try {
                if (new File(\u98ce\u53e3.\u8d4b\u80fd.getCodeCacheDir(), (String)fileArray).exists()) break block7;
                file.mkdir();
            }
            catch (Exception exception) {
                return file;
            }
        }
        fileArray = new File(\u6293\u624b, (String)fileArray).listFiles();
        if (fileArray == null) return file;
        int n = 0;
        int n2 = fileArray.length;
        while (n < n2) {
            block8: {
                File file3;
                File file4;
                File file5 = fileArray[n];
                {
                    if (!file5.isFile() || !StringsKt.endsWith$default((String)file5.getName(), (String)".apk", (boolean)false, (int)2, null)) break block8;
                    file4 = file5;
                }
                File file6 = file3;
                {
                    file3 = new File(file, file5.getName());
                    file4.renameTo(file6);
                }
            }
            ++n;
        }
        return file;
    }

    public static File \u6293\u624b(String object) {
        File file;
        object = \u6253\u78e8.\u8d4b\u80fd(\u6293\u624b, new String[]{object, "lib"});
        ((File)object).mkdirs();
        String string = \u8d4b\u80fd ? "arm64" : "arm";
        File file2 = file;
        file2((File)object, string);
        if (!file2.exists()) {
            if (!\u8f6c\u5316.\u8d4b\u80fd(((File)object).getAbsolutePath(), file.getAbsolutePath())) {
                return object;
            }
        }
        return file;
    }

    public static File \u8d4b\u80fd(boolean bl) {
        File file;
        File file2 = file;
        file = new File(\u98ce\u53e3.\u8d4b\u80fd.getCodeCacheDir(), "apks");
        if (bl) {
            File file3 = file2;
            file3.mkdirs();
            return file3;
        }
        return file2;
    }
}

