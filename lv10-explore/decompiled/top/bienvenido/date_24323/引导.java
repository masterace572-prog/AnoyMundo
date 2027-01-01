/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityClient
 *  android.app.ActivityTaskManager
 *  android.app.ActivityThread$ActivityClientRecord
 *  android.content.Intent
 *  android.os.IBinder
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.ActivityClient;
import android.app.ActivityTaskManager;
import android.app.ActivityThread;
import android.content.Intent;
import android.os.IBinder;
import java.lang.reflect.Method;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u51b7\u542f\u52a8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u5f15\u5bfc
extends \u89e6\u8fbe {
    public static final \u5f15\u5bfc \u8d4b\u80fd = new \u5f15\u5bfc();

    /*
     * WARNING - bad return control flow
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        boolean bl;
        block16: {
            try {
                Object object2 = objectArray[0];
            }
            catch (Throwable throwable) {}
            if (!\u6c34\u4f4d.\u8d4b\u80fd) return method.invoke(object, objectArray);
            if (!(object2 instanceof IBinder)) return method.invoke(object, objectArray);
            \u6bb5\u4f4d.\u6293\u624b.getClass();
            ActivityThread.ActivityClientRecord activityClientRecord = \u6bb5\u4f4d.\u4e2d\u53f0.getActivityClient((IBinder)object2);
            if (activityClientRecord == null) return method.invoke(object, objectArray);
            activityClientRecord = (Intent)\u51b7\u542f\u52a8.\u843d\u5730.\u6293\u624b.\u8d4b\u80fd(activityClientRecord);
            if (activityClientRecord == null) return method.invoke(object, objectArray);
            if (!Intrinsics.areEqual((Object)"android.intent.action.MAIN", (Object)activityClientRecord.getAction())) return method.invoke(object, objectArray);
            if (!activityClientRecord.hasCategory("android.intent.category.LAUNCHER")) return method.invoke(object, objectArray);
            if (activityClientRecord.getCategories().size() != 1) return method.invoke(object, objectArray);
            if (activityClientRecord.getData() != null) return method.invoke(object, objectArray);
            if (activityClientRecord.getType() != null) return method.invoke(object, objectArray);
            if (!\u62bd\u8c61.\u5e73\u53f0) break block16;
            bl = ActivityClient.getInstance().moveActivityTaskToBack((IBinder)object2, false);
            return null;
        }
        bl = ActivityTaskManager.getService().moveActivityTaskToBack((IBinder)object2, false);
        return null;
        return method.invoke(object, objectArray);
    }
}

