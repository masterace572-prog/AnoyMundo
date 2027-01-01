/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Handler
 *  android.os.IBinder
 *  android.os.Looper
 *  android.os.Message
 *  android.os.MessageQueue
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.MessageQueue;
import java.util.concurrent.Callable;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4f53\u611f;
import top.bienvenido.date_24323.\u51b7\u542f\u52a8;
import top.bienvenido.date_24323.\u611f\u77e5;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8d77\u98de;

public final class \u4e0a\u9650
implements Callable {
    public final \u81ea\u6d3d \u8d4b\u80fd = \u771f\u9999.\u8d4b\u80fd(MessageQueue.class, "mMessages");
    public final Object \u6293\u624b;
    public final \u8d77\u98de \u4e2d\u53f0;
    public final \u4f53\u611f \u95ed\u73af;
    public final \u611f\u77e5 \u843d\u5730;

    public \u4e0a\u9650() {
        \u611f\u77e5 \u611f\u77e52;
        \u81ea\u6d3d \u81ea\u6d3d2;
        \u8d77\u98de \u8d77\u98de2;
        \u8d77\u98de \u8d77\u98de3;
        \u81ea\u6d3d \u81ea\u6d3d3 = \u771f\u9999.\u8d4b\u80fd(Handler.class, "mQueue");
        \u6bb5\u4f4d.\u6293\u624b.getClass();
        ((\u4e0a\u9650)((Object)\u611f\u77e53)).\u6293\u624b = \u81ea\u6d3d3.\u8d4b\u80fd(\u6bb5\u4f4d.\u95ed\u73af);
        ((\u4e0a\u9650)((Object)\u611f\u77e53)).\u4e2d\u53f0 = new \u8d77\u98de("token");
        \u8d77\u98de \u8d77\u98de4 = \u8d77\u98de3;
        \u8d77\u98de3 = new \u8d77\u98de("intents");
        ((\u4e0a\u9650)((Object)\u611f\u77e53)).\u95ed\u73af = new \u4f53\u611f(\u8d77\u98de4);
        \u8d77\u98de4 = \u51b7\u542f\u52a8.\u843d\u5730;
        \u8d77\u98de \u8d77\u98de5 = \u8d77\u98de2;
        \u8d77\u98de2 = new \u8d77\u98de("activityInfo");
        if (\u62bd\u8c61.\u8d4b\u80fd) {
            \u8d77\u98de \u8d77\u98de6;
            \u81ea\u6d3d2 = \u8d77\u98de6;
            \u8d77\u98de6 = new \u8d77\u98de("referrer");
        } else {
            \u81ea\u6d3d2 = \u81ea\u6d3d.\u8d4b\u80fd;
        }
        \u4e0a\u9650 \u4e0a\u96502 = \u611f\u77e53;
        \u611f\u77e5 \u611f\u77e53 = \u611f\u77e52;
        \u611f\u77e52 = new \u611f\u77e5(\u8d77\u98de4, \u8d77\u98de5, \u81ea\u6d3d2);
        \u4e0a\u96502.\u843d\u5730 = \u611f\u77e53;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public final Object call() {
        Object object;
        block16: {
            Message message;
            block15: {
                block14: {
                    block13: {
                        block12: {
                            try {
                                if (Intrinsics.areEqual((Object)Looper.myLooper(), (Object)Looper.getMainLooper())) break block12;
                                return null;
                            }
                            catch (Exception exception) {}
                        }
                        message = (Message)this.\u8d4b\u80fd.\u8d4b\u80fd(this.\u6293\u624b);
                        if (message != null) break block13;
                        return null;
                    }
                    \u6bb5\u4f4d.\u6293\u624b.getClass();
                    if (Intrinsics.areEqual((Object)\u6bb5\u4f4d.\u95ed\u73af, (Object)message.getTarget())) break block14;
                    return null;
                }
                int n = message.what;
                if (n == 100) break block15;
                if (n != 112) return null;
                Object object2 = message.obj;
                if (object2 == null) return null;
                this.\u95ed\u73af.invoke(object2);
                return null;
            }
            object = message.obj;
            if (object != null) break block16;
            return null;
        }
        \u611f\u77e5 \u611f\u77e52 = this.\u843d\u5730;
        Object object4 = object;
        object4 = this.\u4e2d\u53f0.\u6293\u624b.\u8d4b\u80fd(object);
        \u611f\u77e52.getClass();
        \u611f\u77e52.\u8d4b\u80fd(object3, (IBinder)object4);
        return null;
    }
}

