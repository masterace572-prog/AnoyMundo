/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.pm.PackageManager
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  android.content.res.Resources
 *  android.util.AttributeSet
 *  com.android.internal.R$styleable
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.util.AttributeSet;
import com.android.internal.R;
import java.util.ArrayList;
import java.util.List;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u9884\u8a00;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u4e32\u8054 {
    public static final List \u8d4b\u80fd(Intent intent, String string, int n, PackageManager packageManager) {
        return packageManager.queryIntentServices(intent.setPackage(string), n);
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static \u9884\u8a00 \u8d4b\u80fd(Resources resources, String string, AttributeSet object, ServiceInfo serviceInfo) {
        Throwable throwable3;
        block9: {
            block8: {
                try {
                    resources = resources.obtainAttributes((AttributeSet)object, R.styleable.AccountAuthenticator);
                }
                catch (Throwable throwable2) {
                    return null;
                }
                object = resources.getString(R.styleable.AccountAuthenticator_accountType);
                if (object == null || ((String)object).length() == 0) break block8;
                Resources resources2 = resources;
                int n = resources2.getResourceId(R.styleable.AccountAuthenticator_label, 0);
                int n2 = resources2.getResourceId(R.styleable.AccountAuthenticator_icon, 0);
                int n3 = resources2.getResourceId(R.styleable.AccountAuthenticator_smallIcon, 0);
                int n4 = resources2.getResourceId(R.styleable.AccountAuthenticator_accountPreferences, 0);
                boolean bl = resources2.getBoolean(R.styleable.AccountAuthenticator_customTokens, false);
                Resources resources3 = resources;
                \u9884\u8a00 \u9884\u8a002 = new \u9884\u8a00((String)object, string, n, n2, n3, n4, bl, serviceInfo);
                resources3.recycle();
                return \u9884\u8a002;
                catch (Throwable throwable3) {
                    break block9;
                }
            }
            resources.recycle();
            return null;
        }
        resources.recycle();
        throw throwable3;
    }

    /*
     * Exception decompiling
     */
    public static \u9884\u8a00 \u8d4b\u80fd(ResolveInfo var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 8[TRYBLOCK] [8 : 113->119)] java.lang.Exception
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

    public static ArrayList \u8d4b\u80fd() {
        Intent intent;
        ArrayList arrayList;
        int n = 128;
        ArrayList arrayList2 = arrayList;
        arrayList = new ArrayList();
        Intent intent2 = intent;
        intent = new Intent("android.accounts.AccountAuthenticator");
        for (Object object : \u8fb9\u754c.\u6293\u624b.\u6293\u624b()) {
            \u8fb9\u754c \u8fb9\u754c2 = \u8fb9\u754c.\u6293\u624b;
            \u8fb9\u754c2.getClass();
            if (\u8fb9\u754c.\u4e2d\u53f0.containsKey(object)) {
                arrayList2.addAll(\u8fb9\u754c2.\u6293\u624b(intent2.setPackage((String)object), null, n));
                continue;
            }
            if ((object = (List)\u98ce\u53e3.\u8d4b\u80fd(arg_0 -> \u4e32\u8054.\u8d4b\u80fd(intent2, (String)object, n, arg_0))) == null) continue;
            arrayList2.addAll(object);
        }
        return arrayList2;
    }
}

