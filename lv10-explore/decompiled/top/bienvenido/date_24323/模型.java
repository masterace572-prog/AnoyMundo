/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.Bundle
 *  android.os.IBinder
 *  kotlin.collections.ArraysKt
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u56e0\u5b50;
import top.bienvenido.date_24323.\u57fa\u56e0;
import top.bienvenido.date_24323.\u57fa\u77f3;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u7a7a\u767d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8d5b\u9053;

public final class \u6a21\u578b
extends \u89e6\u53d1 {
    public static final \u6a21\u578b \u6293\u624b = new \u6a21\u578b();

    public static final Intent \u8d4b\u80fd(IBinder iBinder, Intent intent, Object[] objectArray, \u5e03\u5c40 \u5e03\u5c402) {
        int n = \u6c34\u4f4d.\u6c89\u6dc0;
        Number number = (Number)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, Number.class);
        boolean bl = (number != null ? number.intValue() : -1) >= 0;
        return \u5e03\u5c402.\u8d4b\u80fd(iBinder, intent, n, bl);
    }

    public static boolean \u8d4b\u80fd(Intent object) {
        return (object = object.getAction()) != null && (Intrinsics.areEqual((Object)"android.media.action.IMAGE_CAPTURE", (Object)object) || Intrinsics.areEqual((Object)"android.media.action.IMAGE_CAPTURE_SECURE", (Object)object) || Intrinsics.areEqual((Object)"android.provider.action.MOTION_PHOTO_CAPTURE", (Object)object) || Intrinsics.areEqual((Object)"android.provider.action.MOTION_PHOTO_CAPTURE_SECURE", (Object)object) || Intrinsics.areEqual((Object)"android.media.action.VIDEO_CAPTURE", (Object)object) || Intrinsics.areEqual((Object)"android.intent.action.SEND", (Object)object) || Intrinsics.areEqual((Object)"android.intent.action.SEND_MULTIPLE", (Object)object));
    }

    public final void \u8d4b\u80fd(\u51fa\u51fb \u51fa\u51fb2) {
        \u56e0\u5b50 \u56e0\u5b502;
        \u57fa\u56e0 \u57fa\u56e02;
        \u57fa\u77f3 \u57fa\u77f32;
        \u8d5b\u9053 \u8d5b\u90532;
        \u51fa\u51fb2.\u8d4b\u80fd(new int[]{-1528850031, 1188583438, -1938750181, 1002006553, -764358898, -932892417, 1441231458}, \u89e6\u8fbe2);
        if (\u62bd\u8c61.\u5bf9\u6807) {
            \u771f\u9999.\u8d4b\u80fd(Bundle.class, "intentClass", null);
        }
        \u51fa\u51fb \u51fa\u51fb3 = \u51fa\u51fb2;
        \u89e6\u8fbe \u89e6\u8fbe2 = \u8d5b\u90532;
        \u8d5b\u90532 = new \u8d5b\u9053();
        \u51fa\u51fb3.\u8d4b\u80fd.\u8d4b\u80fd(1076229154, \u89e6\u8fbe2);
        \u89e6\u8fbe2 = \u57fa\u77f32;
        \u57fa\u77f32 = new \u57fa\u77f3();
        \u51fa\u51fb3.\u8d4b\u80fd.\u8d4b\u80fd(-346076689, \u89e6\u8fbe2);
        \u89e6\u8fbe2 = \u57fa\u56e02;
        \u57fa\u56e02 = new \u57fa\u56e0();
        \u51fa\u51fb3.\u8d4b\u80fd.\u8d4b\u80fd(1965957592, \u89e6\u8fbe2);
        \u89e6\u8fbe2 = \u56e0\u5b502;
        \u56e0\u5b502 = new \u56e0\u5b50();
        \u51fa\u51fb3.\u8d4b\u80fd.\u8d4b\u80fd(1621249213, \u89e6\u8fbe2);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        block11: {
            if (\u6c34\u4f4d.\u8d4b\u80fd == false) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
            try {
                var4_4 = var2_2.getParameterTypes();
                var5_7 = Intent.class;
                var7_9 = var3_3.length;
                for (var6_8 = 0; var6_8 < var7_9; ++var6_8) {
                    if (!var5_7.isInstance(var3_3[var6_8])) {
                        continue;
                    }
                    break block11;
                }
            }
            catch (Exception v0) {
                return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
            }
            var6_8 = -1;
        }
        if (var6_8 < 0) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        {
            var4_5 = ArraysKt.indexOf((Object[])var4_4, IBinder.class);
            var4_6 = var4_5 >= 0 ? (IBinder)var3_3[var4_5] : null;
        }
        {
            var5_7 = (Intent)var3_3[var6_8];
            var4_6 = (Intent)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(android.os.IBinder android.content.Intent java.lang.Object[] top.bienvenido.date_24323.\u5e03\u5c40 ), (Ltop/bienvenido/date_24323/\u5e03\u5c40;)Landroid/content/Intent;)((IBinder)var4_6, (Intent)var5_7, (Object[])var3_3));
            if (var4_6 == null) ** GOTO lbl-1000
        }
        {
            var3_3[var6_8] = var4_6;
            if (\u62bd\u8c61.\u5e73\u53f0 == false) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
            var4_6 = (Bundle)\u89e6\u8fbe.\u8d4b\u80fd(var3_3, Bundle.class);
            if (var4_6 == null) return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        }
        {
            v1 = var4_6;
            v1.remove("android.activity.activityType");
            v1.remove("android.activity.launchTypeBubble");
            v1.remove("android.activity.alwaysOnTop");
            v1.remove("android:activity.remoteTransition");
            v1.remove("android:activity.remoteAnimationAdapter");
            v1.remove("android.activity.dismissKeyguardIfInsecure");
            v1.remove("android:activity.overrideTaskTransition");
            v1.remove("android:activity.lockTaskMode");
            v1.remove("android.activity.launchDisplayId");
            v1.remove("android.activity.launchTaskDisplayAreaToken");
            v1.remove("android.activity.transientLaunch");
            v1.remove("android.activity.launchTaskId");
            v1.remove("android.activity.disableStarting");
            return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
        }
lbl-1000:
        // 1 sources

        {
            if (!\u62bd\u8c61.\u8fed\u4ee3 || !\u6a21\u578b.\u8d4b\u80fd(var5_7)) ** GOTO lbl-1000
            v2 = var5_7;
            v2.setFlags(v2.getFlags() | 3);
        }
lbl-1000:
        // 2 sources

        {
            v3 = var3_3;
            v4 = var5_7;
        }
        {
            v3[var6_8] = \u7a7a\u767d.\u8d4b\u80fd(v4);
        }
        return super.\u8d4b\u80fd(var1_1, var2_2, var3_3);
    }
}

