/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.database.IContentObserver
 *  android.net.Uri
 *  android.os.IBinder
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.database.IContentObserver;
import android.net.Uri;
import android.os.IBinder;
import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u723d\u70b9;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u8ba2\u9605;

public final class \u8f93\u8840
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(Uri uri, IContentObserver object, boolean bl, \u8ba2\u9605 \u8ba2\u96052) {
        object = object != null ? object.asBinder() : null;
        \u8ba2\u96052.\u8d4b\u80fd(uri, (IBinder)object, bl);
        return Unit.INSTANCE;
    }

    public static final Unit \u6293\u624b(Uri uri, IContentObserver object, boolean bl, \u8ba2\u9605 \u8ba2\u96052) {
        object = object != null ? object.asBinder() : null;
        \u8ba2\u96052.\u8d4b\u80fd(uri, (IBinder)object, bl);
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        int n;
        int n2;
        Uri[] uriArray;
        boolean bl;
        IContentObserver iContentObserver;
        block10: {
            block9: {
                try {
                    if (objectArray.length >= 6) {
                        objectArray[5] = 22;
                    }
                    iContentObserver = (IContentObserver)objectArray[1];
                    bl = (Boolean)objectArray[2];
                    if (!\u62bd\u8c61.\u7ed9\u5230) break block9;
                    uriArray = (Uri[])objectArray[0];
                    if (uriArray == null) return super.\u8d4b\u80fd(object, method, objectArray);
                    n2 = 0;
                    n = uriArray.length;
                    break block10;
                }
                catch (Throwable throwable) {}
            }
            try {
                Uri uri = (Uri)objectArray[0];
                if (uri == null) return super.\u8d4b\u80fd(object, method, objectArray);
                \u723d\u70b9.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8f93\u8840.\u6293\u624b(uri, iContentObserver, bl, arg_0));
            }
            finally {
                return super.\u8d4b\u80fd(object, method, objectArray);
            }
        }
        while (n2 < n) {
            \u723d\u70b9.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8f93\u8840.\u8d4b\u80fd(uriArray[n2], iContentObserver, bl, arg_0));
            ++n2;
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

