/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Build
 *  kotlin.io.FilesKt
 *  kotlin.text.HexExtensionsKt
 */
package top.bienvenido.date_24323;

import android.os.Build;
import java.io.File;
import kotlin.io.FilesKt;
import kotlin.text.HexExtensionsKt;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u8f6c\u5316;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u798f\u62a5 {
    public static final File \u8d4b\u80fd = \u98ce\u53e3.\u8d4b\u80fd.getDir(HexExtensionsKt.toHexString$default((int)(\u98ce\u53e3.\u6293\u624b + Build.MANUFACTURER + Build.MODEL + Build.BRAND).hashCode(), null, (int)1, null), 0);

    public static void \u8d4b\u80fd(String object, String object2) {
        object = object2 != null && ((String)object2).length() != 0 ? \u6253\u78e8.\u8d4b\u80fd(\u8d4b\u80fd, new String[]{object, object2}) : \u6253\u78e8.\u8d4b\u80fd(\u8d4b\u80fd, new String[]{object});
        if (((File)object).exists()) {
            object2 = FilesKt.walkBottomUp((File)object).iterator();
            while (object2.hasNext()) {
                \u8f6c\u5316.\u8d4b\u80fd((File)object2.next());
            }
            \u8f6c\u5316.\u4e2d\u53f0((File)object);
            return;
        }
    }
}

