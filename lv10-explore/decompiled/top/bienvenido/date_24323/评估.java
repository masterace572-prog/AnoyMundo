/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.job.JobInfo
 */
package top.bienvenido.date_24323;

import android.app.job.JobInfo;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8bc4\u5ba1;

public final class \u8bc4\u4f30
extends \u89e6\u53d1 {
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block5: {
            if (\u6c34\u4f4d.\u8d4b\u80fd) {
                JobInfo jobInfo;
                try {
                    jobInfo = (JobInfo)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, JobInfo.class);
                    if (jobInfo == null) break block5;
                }
                catch (Throwable throwable) {}
                JobInfo jobInfo2 = jobInfo;
                \u8bc4\u5ba1.\u6293\u624b.getClass();
                \u8bc4\u5ba1.\u8d4b\u80fd(jobInfo2);
            }
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

