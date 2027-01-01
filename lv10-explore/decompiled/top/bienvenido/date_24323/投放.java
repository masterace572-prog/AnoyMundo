/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.Bundle
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.Bundle;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u5bfc\u6d41;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u9020\u52bf;

public final class \u6295\u653e
extends \u89e6\u8fbe {
    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            try {
                \u6295\u653e \u6295\u653e2 = (Bundle)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, Bundle.class);
                if (\u6295\u653e2 == null) return \u5bfc\u6d41.\u5e73\u53f0.\u8d4b\u80fd(object, method, objectArray);
                \u9020\u52bf.\u6293\u624b((Bundle)\u6295\u653e2);
                Uri uri = (Uri)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, Uri.class);
                if (uri == null) break block5;
                \u9020\u52bf.\u8d4b\u80fd(uri, (Bundle)\u6295\u653e2);
            }
            catch (Exception exception) {
                return \u5bfc\u6d41.\u5e73\u53f0.\u8d4b\u80fd(object, method, objectArray);
            }
        }
        \u9020\u52bf.\u8d4b\u80fd((Bundle)\u6295\u653e2);
        return \u5bfc\u6d41.\u5e73\u53f0.\u8d4b\u80fd(object, method, objectArray);
    }
}

