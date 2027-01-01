/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.AttributionSourceState
 *  android.content.pm.ProviderInfo
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcelable$Creator
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.AttributionSourceState;
import android.content.pm.ProviderInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcelable;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u56de\u5f52;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u6295\u653e;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u63a8\u5e7f;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8170\u90e8;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u5bfc\u6d41
extends \u89e6\u53d1 {
    public static final \u5bfc\u6d41 \u6293\u624b;
    public static final int \u4e2d\u53f0;
    public static final String \u95ed\u73af;
    public static final \u81ea\u6d3d \u843d\u5730;
    public static final \u8d77\u98de \u6f0f\u6597;
    public static final \u8d77\u98de \u6c89\u6dc0;
    public static final \u8d77\u98de \u7ed9\u5230;
    public static final \u89e6\u8fbe \u5e73\u53f0;

    public static final Unit \u8d4b\u80fd(AttributionSourceState attributionSourceState) {
        block4: {
            try {
                attributionSourceState.uid = Binder.getCallingUid();
            }
            catch (Throwable throwable) {}
            if (!\u62bd\u8c61.\u54cd\u5e94) break block4;
            attributionSourceState.pid = -1;
        }
        return Unit.INSTANCE;
    }

    static {
        block12: {
            \u76ae\u5b9e \u76ae\u5b9e2;
            \u6293\u624b = new \u5bfc\u6d41();
            \u4e2d\u53f0 = \u62bd\u8c61.\u6c89\u6dc0 ? 2 : 1;
            \u95ed\u73af = \u98ce\u53e3.\u6293\u624b + ".service.provider";
            Object object = "asInterface";
            Class[] classArray = new Class[1];
            Object object2 = classArray;
            classArray[0] = IBinder.class;
            Class<?> clazz = Class.forName("android.content.ContentProviderNative");
            object = clazz.getDeclaredMethod((String)object, (Class<?>)object2);
            ((Method)object).setAccessible(true);
            object2 = \u76ae\u5b9e2;
            try {
                \u76ae\u5b9e2 = new \u76ae\u5b9e((Method)object);
            }
            catch (Exception exception) {
                try {
                    object2 = \u81ea\u6d3d.\u8d4b\u80fd;
                }
                catch (Exception exception2) {
                    object2 = \u81ea\u6d3d.\u8d4b\u80fd;
                }
            }
            \u843d\u5730 = object2;
            try {
                if (!\u62bd\u8c61.\u5e73\u53f0) break block12;
            }
            catch (Throwable throwable) {}
            Class<AttributionSourceState> clazz2 = AttributionSourceState.class;
            object = \u5bfc\u6d41::\u8d4b\u80fd;
            object2 = \u771f\u9999.\u8d4b\u80fd(clazz2, "CREATOR");
            ((\u81ea\u6d3d)object2).\u8d4b\u80fd((Object)null, (Object)new \u8170\u90e8((Parcelable.Creator)((\u81ea\u6d3d)object2).\u8d4b\u80fd(null), (Function1)object));
        }
        \u6f0f\u6597 = new \u8d77\u98de("provider");
        \u6c89\u6dc0 = new \u8d77\u98de("info");
        \u7ed9\u5230 = new \u8d77\u98de("mLocal");
        \u5e73\u53f0 = \u672c\u6211.\u8d4b\u80fd(new \u63a8\u5e7f());
    }

    public static Object \u8d4b\u80fd(Object object) {
        \u51fa\u51fb \u51fa\u51fb2;
        block5: {
            \u6295\u653e \u6295\u653e2;
            \u51fa\u51fb \u51fa\u51fb3;
            \u51fa\u51fb2 = \u51fa\u51fb3;
            \u51fa\u51fb3 = new \u51fa\u51fb(object, \u5e73\u53f0);
            try {
                if (!\u62bd\u8c61.\u7ed9\u5230) break block5;
            }
            catch (Exception exception) {}
            \u51fa\u51fb \u51fa\u51fb4 = \u51fa\u51fb2;
            object = \u6295\u653e2;
            \u6295\u653e2 = new \u6295\u653e();
            int n = 107944136;
            \u51fa\u51fb4.\u8d4b\u80fd.\u8d4b\u80fd(n, object);
        }
        return \u51fa\u51fb2.\u95ed\u73af;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method object2, Object[] objectArray) {
        block25: {
            Object object3;
            Object object4;
            block24: {
                block23: {
                    try {
                        if (!\u6c34\u4f4d.\u8d4b\u80fd) {
                            return super.\u8d4b\u80fd(object, (Method)object2, objectArray);
                        }
                        int n = \u4e2d\u53f0;
                        object4 = objectArray[n];
                        if (object4 == null) return super.\u8d4b\u80fd(object, (Method)object2, objectArray);
                        object4 = object4.toString();
                        if (object4 != null) break block23;
                        return super.\u8d4b\u80fd(object, (Method)object2, objectArray);
                    }
                    catch (Exception exception) {}
                }
                if (Intrinsics.areEqual((Object)object4, (Object)\u95ed\u73af)) {
                    return super.\u8d4b\u80fd(object, (Method)object2, objectArray);
                }
                object3 = \u56de\u5f52.\u8d4b\u80fd((String)object4);
                Object object5 = (IBinder)object3.getFirst();
                if (object5 == null) break block24;
                object3 = (String)object3.getSecond();
                if (object3 == null) break block25;
                object5 = \u843d\u5730.\u8d4b\u80fd((Object)null, new Object[]{object5});
                if (object5 == null) break block25;
                \u5bfc\u6d41 \u5bfc\u6d412 = \u6293\u624b;
                Object object6 = object;
                objectArray[n] = object3;
                Object object7 = super.\u8d4b\u80fd(object6, (Method)object2, objectArray);
                \u5bfc\u6d41.\u6f0f\u6597.\u6293\u624b.\u8d4b\u80fd(object7, object5);
                object3 = (ProviderInfo)\u5bfc\u6d41.\u6c89\u6dc0.\u6293\u624b.\u8d4b\u80fd(object7);
                if (object3 == null) return object7;
                object3.authority = object4;
                return object7;
            }
            Object object8 = (ProviderInfo)object3.getThird();
            if (object8 == null) break block25;
            object4 = \u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(((Method)object2).getReturnType());
            \u8d77\u98de \u8d77\u98de2 = \u6c89\u6dc0;
            \u6269\u5c55.\u8d4b\u80fd(object8.applicationInfo);
            // empty try
            \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(object4, object8);
            if (!\u62bd\u8c61.\u5e73\u53f0) return object4;
            object8 = Boolean.TRUE;
            \u5bfc\u6d41.\u7ed9\u5230.\u6293\u624b.\u8d4b\u80fd(object4, object8);
            return object4;
        }
        if ((this = super.\u8d4b\u80fd(object, (Method)object2, objectArray)) == null) {
            return null;
        }
        try {
            object = \u6f0f\u6597;
            object2 = ((\u8d77\u98de)object).\u6293\u624b.\u8d4b\u80fd(this);
            if (object2 == null) {
                return this;
            }
            Object object9 = object;
            object = \u5bfc\u6d41.\u8d4b\u80fd(object2);
            ((\u8d77\u98de)object9).\u6293\u624b.\u8d4b\u80fd(this, object);
            return this;
        }
        catch (Exception exception) {
            return this;
        }
    }
}

