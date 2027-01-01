/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.job.IJobCallback$Stub
 *  android.app.job.JobParameters
 *  android.app.job.JobService
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.os.IBinder
 *  android.os.IInterface
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.app.job.IJobCallback;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.IInterface;
import java.lang.invoke.LambdaMetafactory;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u8425\u6536;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u8e1d\u90e8;
import top.bienvenido.date_24323.\u94fe\u8def;

public abstract class \u9769\u547d
extends JobService {
    public final \u8d77\u98de \u8d4b\u80fd = new \u8d77\u98de("extras");
    public final \u81ea\u6d3d \u6293\u624b;

    public \u9769\u547d() {
        \u81ea\u6d3d \u81ea\u6d3d2 = \u62bd\u8c61.\u540c\u6b65 ? \u771f\u9999.\u8d4b\u80fd(JobParameters.class, "callback") : \u81ea\u6d3d.\u8d4b\u80fd;
        this.\u6293\u624b = \u81ea\u6d3d2;
    }

    public static final JobService \u8d4b\u80fd(ComponentName object, \u7b14\u82af \u7b14\u82af2) {
        if ((object = \u7b14\u82af2.\u8d4b\u80fd((ComponentName)object, \u6c34\u4f4d.\u95ed\u73af)) != null) {
            \u6bb5\u4f4d.\u6293\u624b.getClass();
            object = \u6bb5\u4f4d.\u4ea4\u4ed8.get(object);
            if (object instanceof JobService) {
                return (JobService)object;
            }
            return null;
        }
        return null;
    }

    public final void onNetworkChanged(JobParameters jobParameters) {
        if ((this = this.\u8d4b\u80fd(jobParameters)) != null) {
            this.onNetworkChanged(jobParameters);
            return;
        }
    }

    public final boolean onStartJob(JobParameters jobParameters) {
        if ((this = this.\u8d4b\u80fd(jobParameters)) != null) {
            return this.onStartJob(jobParameters);
        }
        return true;
    }

    public final boolean onStopJob(JobParameters jobParameters) {
        if ((this = this.\u8d4b\u80fd(jobParameters)) != null) {
            return this.onStopJob(jobParameters);
        }
        return true;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final int onStartCommand(Intent object, int n, int n2) {
        String string;
        block5: {
            \u9769\u547d \u9769\u547d2;
            if (object != null) {
                \u9769\u547d2 = (Intent)object.getParcelableExtra("android.intent.extra.INTENT");
            }
            \u9769\u547d2 = null;
            if (\u9769\u547d2 == null) return 2;
            try {
                object = \u5408\u529b.\u6293\u624b;
                string = \u9769\u547d2.getStringExtra("user");
                if (string != null) break block5;
            }
            catch (Exception exception) {
                return 2;
            }
            string = "0";
        }
        ((\u5408\u529b)object).\u843d\u5730((Intent)\u9769\u547d2, string);
        return 2;
    }

    /*
     * Unable to fully structure code
     */
    public final JobService \u8d4b\u80fd(JobParameters var1_1) {
        block9: {
            block12: {
                block11: {
                    block10: {
                        if (var1_1 == null) break block9;
                        try {
                            var2_2 = var1_1.getExtras();
                            if (var2_2 == null) break block9;
                        }
                        catch (Throwable v0) {
                            return null;
                        }
                        var3_3 = ComponentName.unflattenFromString((String)var2_2.getString("mundo_base_string", ""));
                        if (var3_3 != null) break block10;
                        return null;
                    }
                    var2_2 = var2_2.getPersistableBundle("mundo_base_bundle");
                    if (var2_2 != null) break block11;
                    return null;
                }
                if (!\u62bd\u8c61.\u540c\u6b65) ** GOTO lbl27
                var4_4 = (IBinder)this.\u6293\u624b.\u8d4b\u80fd(var1_1);
                if (var4_4 == null) ** GOTO lbl27
                v1 = this;
                var5_5 = IJobCallback.Stub.asInterface((IBinder)var4_4);
                v1.\u6293\u624b.\u8d4b\u80fd((Object)var1_1, (Object)new \u8e1d\u90e8(var4_4, (IInterface)\u56f4\u7ed5.\u8d4b\u80fd(var5_5, \u8425\u6536.\u6293\u624b)));
lbl27:
                // 3 sources

                if ((var3_3 = (JobService)\u94fe\u8def.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(android.content.ComponentName top.bienvenido.date_24323.\u7b14\u82af ), (Ltop/bienvenido/date_24323/\u7b14\u82af;)Landroid/app/job/JobService;)((ComponentName)var3_3))) != null) break block12;
                return null;
            }
            this.\u8d4b\u80fd.\u6293\u624b.\u8d4b\u80fd((Object)var1_1, (Object)var2_2);
            return var3_3;
        }
        return null;
    }
}

