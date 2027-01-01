/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.Activity
 *  android.app.AlertDialog$Builder
 *  android.content.DialogInterface
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.ResolveInfo
 *  android.os.Bundle
 *  android.os.IBinder
 *  kotlin.Metadata
 *  kotlin.Pair
 *  kotlin.Unit
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.mundo.manifest;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u5e73\u53f0\u5316;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u6536\u53e3;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u964d\u7ea7;

@Metadata(mv={2, 2, 0}, k=1, d1={"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003\u00a8\u0006\u0004"}, d2={"Ltop/bienvenido/mundo/manifest/MundoIntermediary;", "Landroid/app/Activity;", "<init>", "()V", "mundo"}, xi=48)
public final class MundoIntermediary
extends Activity {
    public AtomicBoolean \u8d4b\u80fd;

    public MundoIntermediary() {
        AtomicBoolean atomicBoolean;
        Object object = atomicBoolean;
        atomicBoolean = new AtomicBoolean(true);
        v1.\u8d4b\u80fd = object;
    }

    public static final Unit \u8d4b\u80fd(Intent object, \u5e73\u53f0\u5316 \u5e73\u53f0\u53162, MundoIntermediary mundoIntermediary, Intent intent, ArrayList arrayList, PackageManager packageManager) {
        object = packageManager.queryIntentActivities((Intent)object, 131072).iterator();
        while (object.hasNext()) {
            packageManager = ((ResolveInfo)object.next()).activityInfo;
            int n = \u6253\u78e8.\u8d4b\u80fd((ComponentInfo)packageManager).hashCode();
            if (\u753b\u997c.\u8d4b\u80fd(\u5e73\u53f0\u53162.\u8d4b\u80fd, \u5e73\u53f0\u53162.\u6293\u624b, n) >= 0 || Intrinsics.areEqual((Object)packageManager.packageName, (Object)mundoIntermediary.getPackageName()) && Intrinsics.areEqual((Object)intent.getScheme(), (Object)"fbconnect")) continue;
            arrayList.add(packageManager);
        }
        return Unit.INSTANCE;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(ArrayList arrayList, MundoIntermediary mundoIntermediary, Intent intent, Pair object, Intent intent2, AtomicBoolean atomicBoolean, DialogInterface dialogInterface, int n) {
        block3: {
            try {
                arrayList = (ActivityInfo)arrayList.get(n);
                object = \u8fb9\u754c.\u6293\u624b.\u5bf9\u6807(((ActivityInfo)arrayList).packageName) ? (String)object.getSecond() : null;
            }
            catch (Exception exception) {
                break block3;
            }
            {
                mundoIntermediary.\u8d4b\u80fd(intent, (String)object, (ActivityInfo)arrayList, intent2, atomicBoolean);
                return;
            }
        }
        mundoIntermediary.\u8d4b\u80fd(atomicBoolean);
    }

    public static final void \u8d4b\u80fd(MundoIntermediary mundoIntermediary, AtomicBoolean atomicBoolean, DialogInterface dialogInterface, int n) {
        mundoIntermediary.\u8d4b\u80fd(atomicBoolean);
    }

    public static final void \u8d4b\u80fd(MundoIntermediary mundoIntermediary, AtomicBoolean atomicBoolean, DialogInterface dialogInterface) {
        mundoIntermediary.\u8d4b\u80fd(atomicBoolean);
    }

    public static final void \u8d4b\u80fd(AlertDialog.Builder builder) {
        try {
            builder.show();
        }
        catch (Exception exception) {
            return;
        }
    }

    public static final void \u8d4b\u80fd(MundoIntermediary mundoIntermediary, Intent intent, AtomicBoolean atomicBoolean) {
        mundoIntermediary.\u8d4b\u80fd(intent, atomicBoolean);
    }

    public final void onPause() {
        MundoIntermediary mundoIntermediary = this;
        super.onPause();
        mundoIntermediary.finish();
    }

    public final void onNewIntent(Intent intent) {
        AtomicBoolean atomicBoolean;
        MundoIntermediary mundoIntermediary = object;
        MundoIntermediary mundoIntermediary2 = object;
        super.onNewIntent(intent);
        mundoIntermediary2.\u8d4b\u80fd.set(false);
        Object object = atomicBoolean;
        mundoIntermediary2.\u8d4b\u80fd = new AtomicBoolean(true);
        mundoIntermediary.\u6293\u624b(intent, (AtomicBoolean)object);
    }

    public final void onCreate(Bundle bundle) {
        MundoIntermediary mundoIntermediary = mundoIntermediary2;
        super.onCreate(bundle);
        MundoIntermediary mundoIntermediary2 = mundoIntermediary.getIntent();
        mundoIntermediary.\u6293\u624b((Intent)mundoIntermediary2, mundoIntermediary.\u8d4b\u80fd);
    }

    public final void \u8d4b\u80fd(AtomicBoolean atomicBoolean) {
        if (atomicBoolean.get() && !this.isFinishing()) {
            this.finish();
            return;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u8d4b\u80fd(Intent object, String string, ActivityInfo activityInfo, Intent intent, AtomicBoolean atomicBoolean) {
        block9: {
            String string2;
            try {
                string2 = string;
                object.setComponent(\u6253\u78e8.\u8d4b\u80fd((ComponentInfo)activityInfo));
            }
            catch (Exception exception) {
                return;
            }
            if (string2 != null) {
                Object object2 = object;
                String string3 = string;
                string = \u6536\u53e3.\u8d4b\u80fd(intent, object);
                \u516c\u5173.\u6293\u624b.getClass();
                string = \u516c\u5173.\u8d4b\u80fd(object2, string3, (IBinder)string, activityInfo);
            } else {
                string = null;
            }
            if (string != null) {
                object = string;
            }
            int n = 0x10000000;
            if (\u6253\u78e8.\u8d4b\u80fd(object.getFlags(), n)) break block9;
            object.addFlags(0x2000000);
        }
        MundoIntermediary mundoIntermediary = this;
        mundoIntermediary.startActivity((Intent)object);
        mundoIntermediary.\u8d4b\u80fd(atomicBoolean);
    }

    /*
     * Exception decompiling
     */
    public final void \u8d4b\u80fd(Intent var1_1, AtomicBoolean var2_2) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 10[TRYBLOCK] [10 : 103->111)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public final void \u6293\u624b(Intent intent, AtomicBoolean atomicBoolean) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> MundoIntermediary.\u8d4b\u80fd(this, intent, atomicBoolean));
    }
}

