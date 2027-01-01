/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import java.io.Serializable;
import java.util.ArrayList;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u5361\u4f4d;
import top.bienvenido.date_24323.\u59ff\u6001;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.initialize.MNative;

public abstract class \u5361\u70b9 {
    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public static void \u8d4b\u80fd(Bundle object) {
        Object[] objectArray;
        String string;
        IBinder iBinder;
        block12: {
            try {
                iBinder = \u5361\u4f4d.\u95ed\u73af.iterator();
            }
            catch (Exception exception) {}
            break block12;
            while (iBinder.hasNext()) {
                ((Function1)iBinder.next()).invoke(object);
            }
        }
        try {
            iBinder = object.getBinder("https://www.62v.net/jnative/binder");
            if (iBinder == null) return;
            iBinder.linkToDeath((IBinder.DeathRecipient)new \u59ff\u6001(iBinder), 0);
            string = String.valueOf(object.getInt(Integer.TYPE.getName(), 0));
            objectArray = new Object[2];
        }
        catch (Throwable throwable) {}
        Object[] objectArray2 = objectArray;
        objectArray[0] = iBinder;
        objectArray[1] = string;
        ArrayList arrayList = \u5361\u4f4d.\u95ed\u73af;
        MNative.\u8d4b\u80fd(1001, (Serializable)objectArray2);
        {
            catch (Throwable throwable) {
                // MONITOREXIT : arrayList
                throw throwable;
            }
        }
        // MONITOREXIT : arrayList
        return;
    }

    public static void \u8d4b\u80fd() {
        block3: {
            Bundle bundle;
            try {
                bundle = \u98ce\u53e3.\u8d4b\u80fd.getContentResolver().call(Uri.parse((String)("content://" + \u98ce\u53e3.\u6293\u624b + ".service.provider")), "method", null, null);
                if (bundle == null) break block3;
            }
            catch (Exception exception) {}
            \u5361\u70b9.\u8d4b\u80fd(bundle);
            return;
        }
    }
}

