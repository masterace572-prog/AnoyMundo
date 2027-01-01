/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.database.IContentObserver
 *  android.net.Uri
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.database.IContentObserver;
import android.net.Uri;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u723d\u70b9;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u8ba2\u9605;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u6253\u9020
extends \u89e6\u53d1 {
    public static final Unit \u8d4b\u80fd(Uri uri, Object[] objectArray, IContentObserver iContentObserver, \u8ba2\u9605 \u8ba2\u96052) {
        boolean bl = (Boolean)objectArray[1];
        \u8ba2\u96052.\u6293\u624b(uri, iContentObserver.asBinder(), bl);
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block7: {
            try {
                Uri uri = (Uri)objectArray[0];
                IContentObserver iContentObserver = (IContentObserver)objectArray[2];
                if (uri == null || iContentObserver == null) break block7;
                \u723d\u70b9.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u6253\u9020.\u8d4b\u80fd(uri, objectArray, iContentObserver, arg_0));
            }
            catch (Throwable throwable) {}
        }
        try {
            if (!\u62bd\u8c61.\u843d\u5730) return super.\u8d4b\u80fd(object, method, objectArray);
            objectArray[4] = 22;
            if (!\u62bd\u8c61.\u5bf9\u9f50) return super.\u8d4b\u80fd(object, method, objectArray);
            if (!Intrinsics.areEqual((Object)objectArray[objectArray.length - 2], (Object)-2)) return super.\u8d4b\u80fd(object, method, objectArray);
            objectArray[objectArray.length - 2] = \u98ce\u53e3.\u95ed\u73af;
        }
        finally {
            return super.\u8d4b\u80fd(object, method, objectArray);
        }
    }
}

