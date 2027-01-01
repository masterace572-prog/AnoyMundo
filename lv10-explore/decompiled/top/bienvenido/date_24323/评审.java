/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.job.JobInfo
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.os.IBinder
 *  android.os.PersistableBundle
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.app.job.JobInfo;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.PersistableBundle;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u5e73\u53f0\u5316;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8bc4\u4f30;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u94fe\u8def;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.ext.MundoServiceConnection;
import top.bienvenido.mundo.manifest.MundoService$Companion$STUB;

public final class \u8bc4\u5ba1
extends \u96c6\u6210 {
    public static final \u8bc4\u5ba1 \u6293\u624b = new \u8bc4\u5ba1();
    public static final \u8d77\u98de \u4e2d\u53f0 = new \u8d77\u98de("service");
    public static final \u8d77\u98de \u95ed\u73af = new \u8d77\u98de("extras");
    public static final \u5e73\u53f0\u5316 \u843d\u5730 = new \u5e73\u53f0\u5316(8);

    public static final int \u8d4b\u80fd(ComponentName componentName, \u7b14\u82af \u7b14\u82af2) {
        return \u7b14\u82af2.\u6293\u624b(new Intent().setComponent(componentName), (IBinder)new MundoServiceConnection(null), \u6c34\u4f4d.\u95ed\u73af);
    }

    public static void \u8d4b\u80fd(JobInfo jobInfo) {
        ComponentName componentName;
        PersistableBundle persistableBundle;
        ComponentName componentName2 = jobInfo.getService();
        String string = \u98ce\u53e3.\u6293\u624b;
        if (Intrinsics.areEqual((Object)componentName2.getPackageName(), (Object)string)) {
            return;
        }
        \u5e73\u53f0\u5316 \u5e73\u53f0\u53162 = \u843d\u5730;
        if (\u5e73\u53f0\u53162.\u8d4b\u80fd(componentName2.getClassName().hashCode())) {
            \u94fe\u8def.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8bc4\u5ba1.\u8d4b\u80fd(componentName2, arg_0));
            if (\u5e73\u53f0\u53162.\u6293\u624b > 128) {
                \u5e73\u53f0\u53162.\u6293\u624b = 0;
            }
        }
        \u5e73\u53f0\u53162 = persistableBundle;
        \u5e73\u53f0\u53162();
        \u5e73\u53f0\u53162.putPersistableBundle("mundo_base_bundle", jobInfo.getExtras());
        persistableBundle.putString("mundo_base_string", componentName2.flattenToString());
        \u8bc4\u5ba1.\u95ed\u73af.\u6293\u624b.\u8d4b\u80fd((Object)jobInfo, (Object)\u5e73\u53f0\u53162);
        componentName2 = componentName;
        componentName = new ComponentName(string, MundoService$Companion$STUB.class.getName() + \u6c34\u4f4d.\u6c89\u6dc0);
        \u8bc4\u5ba1.\u4e2d\u53f0.\u6293\u624b.\u8d4b\u80fd((Object)jobInfo, (Object)componentName2);
    }

    @Override
    public final void \u8d4b\u80fd() {
        \u8bc4\u4f30 \u8bc4\u4f302;
        \u8bc4\u5ba1 \u8bc4\u5ba12 = object;
        Object object = \u672c\u6211.\u4e2d\u53f0;
        \u8bc4\u5ba12.\u8d4b\u80fd = object;
        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("jobscheduler", (\u89e6\u8fbe)object, null)) == null) {
            return;
        }
        Object object2 = object;
        int[] nArray = new int[3];
        object = nArray;
        nArray[0] = 2027195101;
        nArray[1] = -697920873;
        nArray[2] = -1594257912;
        \u8bc4\u4f30 \u8bc4\u4f303 = \u8bc4\u4f302;
        \u8bc4\u4f302 = new \u8bc4\u4f30();
        ((\u51fa\u51fb)object2).\u8d4b\u80fd((int[])object, \u8bc4\u4f303);
    }
}

