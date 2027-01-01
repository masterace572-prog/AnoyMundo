/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.AppCompatCallbacks
 *  android.graphics.Compatibility
 *  android.graphics.RecordingCanvas
 *  android.os.StrictMode
 *  dalvik.system.ZipPathValidator
 *  kotlin.collections.ArraysKt
 */
package top.bienvenido.date_24323;

import android.app.AppCompatCallbacks;
import android.graphics.Compatibility;
import android.graphics.RecordingCanvas;
import android.os.StrictMode;
import dalvik.system.ZipPathValidator;
import java.security.Security;
import kotlin.collections.ArraysKt;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8d77\u98de;

public abstract class \u5e38\u6001\u5316 {
    public static void \u8d4b\u80fd() {
        block10: {
            try {
                if (!\u62bd\u8c61.\u4e2d\u53f0) break block10;
            }
            catch (Throwable throwable) {}
            \u81ea\u6d3d \u81ea\u6d3d2 = \u771f\u9999.\u6293\u624b(StrictMode.class, "disableDeathOnFileUriExposure");
            \u81ea\u6d3d2.\u8d4b\u80fd((Object)null, new Object[0]);
            if (!\u62bd\u8c61.\u6f0f\u6597) break block10;
            Security.removeProvider("AndroidNSSP");
            if (!\u62bd\u8c61.\u6c89\u6dc0) break block10;
            \u771f\u9999.\u8d4b\u80fd(RecordingCanvas.class, "MAX_BITMAP_SIZE", Integer.MAX_VALUE);
            if (!\u62bd\u8c61.\u7ed9\u5230) break block10;
            \u5e38\u6001\u5316.\u6293\u624b();
            if (!\u62bd\u8c61.\u5e73\u53f0) break block10;
            Compatibility.setTargetSdkVersion((int)3);
            if (!\u62bd\u8c61.\u540c\u6b65) break block10;
            ZipPathValidator.clearCallback();
            return;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u6293\u624b() {
        Object object;
        block8: {
            long[] lArray;
            Object object2;
            block7: {
                \u8d77\u98de \u8d77\u98de2;
                try {
                    object2 = "disabledCompatChanges";
                }
                catch (Throwable throwable) {
                    return;
                }
                object = \u8d77\u98de2;
                \u8d77\u98de2 = new \u8d77\u98de((String)object2);
                \u6bb5\u4f4d.\u6293\u624b.getClass();
                object2 = \u6bb5\u4f4d.\u6f0f\u6597;
                lArray = (long[])\u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(object2);
                if (lArray != null) break block7;
                return;
            }
            \u8d77\u98de \u8d77\u98de3 = object;
            long[] lArray2 = ArraysKt.plus((long[])lArray, (long[])new long[]{218865702L, 154726397L, 241104082L, 255371817L, 160794467L, 148963590L, 171317480L, 144027538L, 148964793L, 169887240L, 147798919L, 309578419L, 270674727L, 463348571L});
            object = lArray2;
            ArraysKt.sort((long[])lArray2);
            \u8d77\u98de3.\u6293\u624b.\u8d4b\u80fd(object2, object);
            if (!\u62bd\u8c61.\u5bf9\u9f50) break block8;
            Object object3 = object;
            object = "mLoggableCompatChanges";
            AppCompatCallbacks.install((long[])object3, (long[])((long[])new \u8d77\u98de((String)object).\u6293\u624b.\u8d4b\u80fd(object2)));
            return;
        }
        AppCompatCallbacks.install((long[])object);
    }
}

