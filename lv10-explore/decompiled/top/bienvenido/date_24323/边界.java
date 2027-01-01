/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.NotificationChannel
 *  android.app.NotificationManager
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.PackageManager$ComponentEnabledSetting
 *  android.content.pm.ProviderInfo
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  android.os.ConditionVariable
 *  kotlin.Pair
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function0
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.functions.Function4
 *  kotlin.jvm.internal.Intrinsics
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.ConditionVariable;
import java.io.File;
import java.io.Serializable;
import java.lang.invoke.LambdaMetafactory;
import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u5206\u53d1;
import top.bienvenido.date_24323.\u53d8\u91cf;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u573a\u57df;
import top.bienvenido.date_24323.\u58c1\u5792;
import top.bienvenido.date_24323.\u5916\u5305;
import top.bienvenido.date_24323.\u5934\u90e8;
import top.bienvenido.date_24323.\u5dee\u5f02\u5316;
import top.bienvenido.date_24323.\u6001\u52bf;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6388\u6743;
import top.bienvenido.date_24323.\u64cd\u76d8;
import top.bienvenido.date_24323.\u671f\u6743;
import top.bienvenido.date_24323.\u67b6\u6784;
import top.bienvenido.date_24323.\u6807\u6746;
import top.bienvenido.date_24323.\u6807\u914d;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u6d41\u5931;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u798f\u62a5;
import top.bienvenido.date_24323.\u7cfb\u7edf;
import top.bienvenido.date_24323.\u81ea\u6211;
import top.bienvenido.date_24323.\u89e6\u53ca;
import top.bienvenido.date_24323.\u8f6c\u5316;
import top.bienvenido.date_24323.\u8fdb\u5316;
import top.bienvenido.date_24323.\u951a\u70b9;
import top.bienvenido.date_24323.\u957f\u5c3e;
import top.bienvenido.date_24323.\u9608\u503c;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u9884\u5224;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.common.initialize.MNative;

public final class \u8fb9\u754c
extends \u6388\u6743 {
    public static final \u8fb9\u754c \u6293\u624b = new \u8fb9\u754c();
    public static final \u515c\u5e95 \u4e2d\u53f0 = new \u515c\u5e95(0);
    public static final \u515c\u5e95 \u95ed\u73af = new \u515c\u5e95(0);
    public static final ConditionVariable \u843d\u5730 = new ConditionVariable();
    public static final \u6241\u5e73\u5316 \u6f0f\u6597;

    @Override
    public final boolean \u5bf9\u6807(String string) {
        return \u4e2d\u53f0.containsKey(string) || \u95ed\u73af.containsKey(string);
        {
        }
    }

    @Override
    public final boolean \u95ed\u73af(String string) {
        return \u4e2d\u53f0.containsKey(string);
    }

    @Override
    public final PackageInfo \u4e2d\u53f0(String string, int n) {
        block5: {
            block4: {
                Object object;
                try {
                    object = (\u64cd\u76d8)\u4e2d\u53f0.get(string);
                    if (object == null) break block4;
                }
                catch (Exception exception) {
                    break block5;
                }
                object = ((\u64cd\u76d8)object).\u4e2d\u53f0;
                if (object == null) break block4;
                return \u8fdb\u5316.\u8d4b\u80fd.\u8d4b\u80fd((PackageInfo)object, n);
            }
            return null;
        }
        return null;
    }

    @Override
    public final ApplicationInfo \u6293\u624b(String string, int n) {
        block4: {
            block3: {
                try {
                    \u64cd\u76d8 \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(string);
                    if (\u64cd\u76d82 == null) break block3;
                }
                catch (Exception exception) {
                    break block4;
                }
                return \u64cd\u76d82.\u95ed\u73af;
            }
            return null;
        }
        return null;
    }

    @Override
    public final ActivityInfo \u6293\u624b(ComponentName componentName) {
        return (ActivityInfo)\u8fb9\u754c.\u6f0f\u6597(componentName);
    }

    @Override
    public final ActivityInfo \u95ed\u73af(ComponentName componentName) {
        return (ActivityInfo)\u8fb9\u754c.\u6f0f\u6597(componentName);
    }

    @Override
    public final ServiceInfo \u843d\u5730(ComponentName componentName) {
        return (ServiceInfo)\u8fb9\u754c.\u6f0f\u6597(componentName);
    }

    @Override
    public final ProviderInfo \u4e2d\u53f0(ComponentName componentName) {
        return (ProviderInfo)\u8fb9\u754c.\u6f0f\u6597(componentName);
    }

    @Override
    public final List \u4e2d\u53f0(Intent object, String string, int n) {
        \u9608\u503c \u9608\u503c2;
        Intent intent = object;
        Object object2 = \u9608\u503c2;
        \u9608\u503c2 = new \u9608\u503c((Object)\u573a\u57df.\u8d4b\u80fd);
        object = \u67b6\u6784.\u8d4b\u80fd;
        return \u8fb9\u754c.\u8d4b\u80fd(intent, string, n, (Function2)object2, (Function4)object);
    }

    @Override
    public final List \u8d4b\u80fd(Intent object, String string, int n) {
        \u6001\u52bf \u6001\u52bf2;
        Intent intent = object;
        Object object2 = \u6001\u52bf2;
        \u6001\u52bf2 = new \u6001\u52bf((Object)\u951a\u70b9.\u8d4b\u80fd);
        object = \u6807\u6746.\u8d4b\u80fd;
        return \u8fb9\u754c.\u8d4b\u80fd(intent, string, n, (Function2)object2, (Function4)object);
    }

    @Override
    public final ResolveInfo \u95ed\u73af(Intent intent, String string, int n) {
        return (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(this.\u6293\u624b(intent, string, n)));
    }

    @Override
    public final ResolveInfo \u843d\u5730(Intent intent, String string, int n) {
        return (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(this.\u4e2d\u53f0(intent, string, n)));
    }

    @Override
    public final List \u6293\u624b(Intent object, String string, int n) {
        \u58c1\u5792 \u58c1\u57922;
        Intent intent = object;
        Object object2 = \u58c1\u57922;
        \u58c1\u57922 = new \u58c1\u5792((Object)\u53d8\u91cf.\u8d4b\u80fd);
        object = \u671f\u6743.\u8d4b\u80fd;
        return \u8fb9\u754c.\u8d4b\u80fd(intent, string, n, (Function2)object2, (Function4)object);
    }

    @Override
    public final List \u6f0f\u6597(Intent object, String string, int n) {
        \u7cfb\u7edf \u7cfb\u7edf2;
        Intent intent = object;
        Object object2 = \u7cfb\u7edf2;
        \u7cfb\u7edf2 = new \u7cfb\u7edf((Object)\u6807\u914d.\u8d4b\u80fd);
        object = \u957f\u5c3e.\u8d4b\u80fd;
        return \u8fb9\u754c.\u8d4b\u80fd(intent, string, n, (Function2)object2, (Function4)object);
    }

    @Override
    public final ProviderInfo \u7ed9\u5230(String string) {
        try {
            return (ProviderInfo)\u6f0f\u6597.\u8d4b\u80fd(string.hashCode());
        }
        catch (Exception exception) {
            return null;
        }
    }

    @Override
    public final String \u8fed\u4ee3(String string) {
        return new File(\u81ea\u6211.\u8d4b\u80fd, string).getAbsolutePath();
    }

    @Override
    public final void \u540c\u6b65(String string) {
        if (string != null) {
            File file;
            try {
                File file2 = new File(string);
                file = file2;
                file2.mkdirs();
            }
            catch (Exception exception) {}
            \u81ea\u6211.\u8d4b\u80fd = file;
            return;
        }
    }

    @Override
    public final int \u4f18\u5316(String string) {
        block3: {
            try {
                \u64cd\u76d8 \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(string);
                if (\u64cd\u76d82 == null) break block3;
            }
            catch (Exception exception) {}
            return \u64cd\u76d82.\u95ed\u73af.uid;
        }
        return -1;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final String[] \u6c89\u6dc0(int n) {
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        arrayList = new ArrayList();
        try {
            for (Map.Entry entry : \u4e2d\u53f0.entrySet()) {
                if (((\u64cd\u76d8)entry.getValue()).\u95ed\u73af.uid != n) continue;
                arrayList2.add(entry.getKey());
            }
        }
        catch (Exception exception) {}
        {
            continue;
            return arrayList2.toArray(\u4e0b\u6c89.\u95ed\u73af);
        }
        return arrayList2.toArray(\u4e0b\u6c89.\u95ed\u73af);
    }

    @Override
    public final String \u8d4b\u80fd(int n) {
        block7: {
            Map.Entry entry;
            Iterator iterator = \u4e2d\u53f0.entrySet().iterator();
            while (true) {
                if (!iterator.hasNext()) break block7;
                entry = (Map.Entry)iterator.next();
                if (((\u64cd\u76d8)entry.getValue()).\u95ed\u73af.uid != n) continue;
                break;
            }
            try {
                return (String)entry.getKey();
            }
            catch (Exception exception) {}
        }
        return null;
    }

    @Override
    public final String[] \u8d4b\u80fd(int[] nArray) {
        if (nArray == null) {
            return null;
        }
        boolean bl = false;
        String[] stringArray = new String[nArray.length];
        int n = nArray.length;
        for (int i = 0; i < n; ++i) {
            String string;
            try {
                string = this.\u8d4b\u80fd(nArray[i]);
                if (string == null) continue;
            }
            catch (Exception exception) {}
            stringArray[i] = string;
            bl = true;
            continue;
        }
        if (bl) {
            return stringArray;
        }
        return null;
    }

    @Override
    public final int \u6f0f\u6597(String string) {
        block8: {
            if (string != null) {
                \u64cd\u76d8 \u64cd\u76d82;
                Iterator iterator = \u4e2d\u53f0.values().iterator();
                while (true) {
                    if (!iterator.hasNext()) break block8;
                    String string2 = string;
                    \u64cd\u76d82 = (\u64cd\u76d8)iterator.next();
                    if (!Intrinsics.areEqual((Object)string2, (Object)\u64cd\u76d82.\u4e2d\u53f0.sharedUserId)) continue;
                    break;
                }
                try {
                    return \u64cd\u76d82.\u95ed\u73af.uid;
                }
                catch (Exception exception) {}
            }
        }
        return -1;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final int \u8d4b\u80fd(String object, int n) {
        Function0 function0;
        boolean bl;
        try {
            Object object2 = MNative.\u8d4b\u80fd(15699, null);
            if (object2 == null) return -11;
            bl = Boolean.parseBoolean(object2.toString());
        }
        catch (Throwable throwable) {}
        return -11;
        if (!bl) {
            return -11;
        }
        try {
            Pair pair;
            function0 = () -> \u8fb9\u754c.\u590d\u76d8((String)object);
            switch (n) {
                default: {
                    return -10;
                }
                case 4: {
                    pair = \u9884\u5224.\u8d4b\u80fd((File)function0.invoke(), true);
                    break;
                }
                case 3: {
                    pair = \u9884\u5224.\u4e2d\u53f0((File)function0.invoke(), true);
                    break;
                }
                case 2: {
                    \u8fb9\u754c.\u5012\u903c((String)object);
                    return 1;
                }
                case 1: {
                    pair = \u9884\u5224.\u8d4b\u80fd((File)function0.invoke(), false);
                    break;
                }
                case 0: {
                    pair = \u9884\u5224.\u4e2d\u53f0((File)function0.invoke(), false);
                }
            }
            function0 = pair;
            object = (\u64cd\u76d8)function0.getSecond();
            if (object == null) return ((Number)function0.getFirst()).intValue();
        }
        catch (Exception exception) {
            return -1;
        }
        Object object3 = object;
        \u64cd\u76d8 \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.put(((\u5934\u90e8)object).\u8d4b\u80fd, object);
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u8fb9\u754c.\u8d4b\u80fd((\u64cd\u76d8)object3, \u64cd\u76d82));
        return ((Number)function0.getFirst()).intValue();
    }

    @Override
    public final void \u7ed9\u5230(String string, String string2) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u8fb9\u754c.\u8fed\u4ee3(string, string2));
    }

    @Override
    public final void \u4e2d\u53f0(String string, String string2) {
        if (string2 != null && string2.length() != 0) {
            \u8fb9\u754c.\u540c\u6b65(string, string2);
            return;
        }
        \u8fb9\u754c.\u5347\u7ea7(string);
    }

    @Override
    public final String[] \u6c89\u6dc0(String string) {
        block6: {
            block5: {
                Object object;
                try {
                    object = (\u64cd\u76d8)\u4e2d\u53f0.get(string);
                    if (object != null) break block5;
                }
                catch (Exception exception) {}
                object = (\u5934\u90e8)\u95ed\u73af.get(string);
            }
            if (object == null) break block6;
            if (((\u5934\u90e8)object).\u6293\u624b.isEmpty()) break block6;
            return ((AbstractCollection)((\u5934\u90e8)object).\u6293\u624b).toArray(\u4e0b\u6c89.\u95ed\u73af);
        }
        return new String[]{"0"};
    }

    @Override
    public final void \u6c89\u6dc0() {
        \u843d\u5730.block(10000L);
    }

    @Override
    public final boolean \u6293\u624b(String string) {
        block9: {
            block10: {
                if (string == null) {
                    new Thread(\u8fb9\u754c::\u54cd\u5e94).start();
                    return true;
                }
                try {}
                catch (Exception exception) {}
                if (!new File(\u89e6\u53ca.\u6293\u624b, string).exists()) break block9;
                \u8fb9\u754c \u8fb9\u754c2 = file;
                File file = \u89e6\u53ca.\u8d4b\u80fd(string);
                if (\u8fb9\u754c2.\u8d4b\u80fd(file.getAbsolutePath(), 4) >= 0) break block10;
                return false;
            }
            Object object = file;
            \u8f6c\u5316.\u4e2d\u53f0((File)object);
            return true;
        }
        return false;
    }

    @Override
    public final void \u6293\u624b(int n) {
        if (n == 0) {
            \u5916\u5305.\u8d4b\u80fd();
            return;
        }
        \u5916\u5305.\u8d4b\u80fd = new \u6241\u5e73\u5316(0);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final boolean \u843d\u5730(String string) {
        int n;
        try {
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = \u5916\u5305.\u8d4b\u80fd;
            n = string != null ? string.hashCode() : 0;
        }
        catch (Exception exception) {
            return false;
        }
        {
            if (\u753b\u997c.\u8d4b\u80fd(\u6241\u5e73\u53162.\u8d4b\u80fd, \u6241\u5e73\u53162.\u4e2d\u53f0, n) < 0) return false;
            return true;
        }
    }

    @Override
    public final void \u8d4b\u80fd(List list) {
        block4: {
            try {
                if (list.isEmpty()) break block4;
            }
            catch (Throwable throwable) {}
            List list2 = list;
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u8fb9\u754c.\u6293\u624b(list2));
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(ComponentName componentName, int n) {
        block4: {
            try {
                \u64cd\u76d8 \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(componentName.getPackageName());
                if (\u64cd\u76d82 == null) break block4;
            }
            catch (Exception exception) {}
            \u64cd\u76d8 \u64cd\u76d83 = \u64cd\u76d82;
            ComponentName componentName2 = componentName;
            \u964d\u7ea7.\u6293\u624b.execute(() -> \u8fb9\u754c.\u8d4b\u80fd(\u64cd\u76d83, componentName2, n));
            return;
        }
    }

    @Override
    public final int \u8d4b\u80fd(ComponentName componentName) {
        block3: {
            try {
                \u64cd\u76d8 \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(componentName.getPackageName());
                if (\u64cd\u76d82 != null) break block3;
                return -1;
            }
            catch (Exception exception) {
                return 0;
            }
        }
        return \u64cd\u76d82.\u6c89\u6dc0.\u8d4b\u80fd(componentName.getClassName());
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final ArrayList \u4e2d\u53f0(int n) {
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        Object object = \u4e2d\u53f0;
        arrayList = new ArrayList(((\u515c\u5e95)object).\u4e2d\u53f0);
        try {
            object = ((AbstractMap)object).values().iterator();
        }
        catch (Exception exception) {}
        return arrayList2;
        while (object.hasNext()) {
            arrayList2.add(\u8fdb\u5316.\u8d4b\u80fd.\u8d4b\u80fd(((\u64cd\u76d8)object.next()).\u4e2d\u53f0, n));
        }
        return arrayList2;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final ArrayList \u843d\u5730(int n) {
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        Object object = \u4e2d\u53f0;
        arrayList = new ArrayList(((\u515c\u5e95)object).\u4e2d\u53f0);
        try {
            object = ((AbstractMap)object).values().iterator();
        }
        catch (Exception exception) {}
        return arrayList2;
        while (object.hasNext()) {
            arrayList2.add(((\u64cd\u76d8)object.next()).\u95ed\u73af);
        }
        return arrayList2;
    }

    /*
     * Exception decompiling
     */
    @Override
    public final ArrayList \u5e73\u53f0(String var1_1, String var2_2) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 8[TRYBLOCK] [8 : 109->113)] java.lang.Exception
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

    @Override
    public final ArrayList \u6293\u624b() {
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        \u515c\u5e95 \u515c\u5e952 = \u4e2d\u53f0;
        \u515c\u5e95 \u515c\u5e953 = \u95ed\u73af;
        try {
            new ArrayList(\u515c\u5e952.\u4e2d\u53f0 + \u515c\u5e953.\u4e2d\u53f0).addAll(\u515c\u5e952.keySet());
        }
        catch (Exception exception) {
            return arrayList2;
        }
        arrayList2.addAll(\u515c\u5e953.keySet());
        return arrayList2;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(String object, \u64cd\u76d8 \u64cd\u76d82) {
        block6: {
            \u64cd\u76d8 \u64cd\u76d83;
            try {
                \u64cd\u76d83 = \u64cd\u76d82;
            }
            catch (Exception exception) {}
            // empty try
            \u8f6c\u5316.\u4e2d\u53f0(new File(\u89e6\u53ca.\u6293\u624b, (String)object));
            if (\u64cd\u76d83 == null) break block6;
            object = \u6293\u624b;
            PackageInfo packageInfo = \u64cd\u76d82.\u4e2d\u53f0;
            object.getClass();
            \u8fb9\u754c.\u6293\u624b(packageInfo);
            return;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u4ea4\u4ed8(String string) {
        block6: {
            String string2;
            NotificationManager notificationManager;
            \u6293\u624b.getClass();
            try {
                if (!\u62bd\u8c61.\u843d\u5730) break block6;
                notificationManager = (NotificationManager)\u98ce\u53e3.\u8d4b\u80fd.getSystemService(NotificationManager.class);
                String string3 = \u5206\u53d1.\u8d4b\u80fd(string);
                Iterator iterator = notificationManager.getNotificationChannels().iterator();
                while (iterator.hasNext()) {
                    string2 = ((NotificationChannel)iterator.next()).getId();
                    if (!StringsKt.startsWith$default((String)string2, (String)string3, (boolean)false, (int)2, null)) continue;
                }
                break block6;
            }
            catch (Exception exception) {}
            {
                try {
                    notificationManager.deleteNotificationChannel(string2);
                }
                catch (Exception exception) {}
                continue;
                break;
            }
        }
        \u8f6c\u5316.\u4e2d\u53f0(new File(\u81ea\u6211.\u8d4b\u80fd, string));
    }

    public static final void \u805a\u7126(String string) {
        try {
            \u798f\u62a5.\u8d4b\u80fd(string, null);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static final void \u5bf9\u6807(String string, String string2) {
        try {
            \u5408\u529b.\u6293\u624b.\u95ed\u73af(string, string2);
            \u798f\u62a5.\u8d4b\u80fd(string, string2);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u5bf9\u9f50(String var0, String var1_1) {
        try {
            \u8fb9\u754c.\u6293\u624b.getClass();
        }
        catch (Exception v0) {
            return;
        }
        {
            var2_2 /* !! */  = (\u64cd\u76d8)\u8fb9\u754c.\u4e2d\u53f0.get(var0);
            if (var2_2 /* !! */  != null) ** GOTO lbl9
        }
        {
            var2_2 /* !! */  = (\u5934\u90e8)\u8fb9\u754c.\u95ed\u73af.get(var0);
lbl9:
            // 2 sources

            if (var2_2 /* !! */  == null) ** GOTO lbl-1000
            var2_2 /* !! */ .\u6293\u624b.remove(var1_1);
        }
lbl-1000:
        // 2 sources

        {
            v1 = var0;
            v2 = var1_1;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u5bf9\u6807(java.lang.String java.lang.String ), ()V)((String)v1, (String)v2));
            return;
        }
    }

    public static final void \u5e73\u53f0() {
        try {
            \u81ea\u6211.\u8d4b\u80fd();
            \u6293\u624b.getClass();
        }
        catch (Throwable throwable) {
            \u843d\u5730.open();
            return;
        }
        \u8fb9\u754c.\u540c\u6b65();
        \u843d\u5730.open();
    }

    public static final PackageInfo \u8d4b\u80fd(String string, PackageManager packageManager) {
        return packageManager.getPackageInfo(string, 512);
    }

    public static final void \u68b3\u7406(String string) {
        if (!\u6293\u624b.\u6293\u624b(string)) {
            \u8fb9\u754c.\u5347\u7ea7(string);
            return;
        }
    }

    public static final void \u8d4b\u80fd(\u64cd\u76d8 object) {
        \u64cd\u76d8 \u64cd\u76d82;
        \u64cd\u76d8 \u64cd\u76d83;
        try {
            \u64cd\u76d8 \u64cd\u76d84 = object;
            \u64cd\u76d83 = \u64cd\u76d84;
            \u64cd\u76d82 = \u64cd\u76d84;
            \u8fdb\u5316.\u8d4b\u80fd(\u64cd\u76d84, 0);
            object = \u6293\u624b;
        }
        catch (Throwable throwable) {
            return;
        }
        PackageInfo packageInfo = \u64cd\u76d82.\u4e2d\u53f0;
        object.getClass();
        \u8fb9\u754c.\u8d4b\u80fd(packageInfo);
        \u64cd\u76d83.\u6c89\u6dc0.\u8d4b\u80fd();
    }

    public static final File \u590d\u76d8(String object) {
        Class<?> clazz;
        try {
            clazz = (Class<?>)MNative.\u8d4b\u80fd(15703, (Serializable)((Object)"f78022a4c148f428e4ea387a72dd75b2"));
        }
        catch (Throwable throwable) {
            clazz = null;
        }
        if (clazz != null) {
            Class<?> clazz2 = clazz;
            clazz = object.getClass();
            object = (File)clazz2.getConstructor(clazz).newInstance(object);
            if (object != null) {
                return object;
            }
        }
        throw new UnsupportedOperationException();
    }

    public static final void \u8d4b\u80fd(\u64cd\u76d8 object, \u64cd\u76d8 \u64cd\u76d82) {
        \u64cd\u76d8 \u64cd\u76d83;
        int n = \u64cd\u76d82 != null ? 2 : 1;
        try {
            \u64cd\u76d8 \u64cd\u76d84 = object;
            \u64cd\u76d83 = \u64cd\u76d84;
            \u8fdb\u5316.\u8d4b\u80fd(\u64cd\u76d84, n);
            object = \u6293\u624b;
        }
        catch (Exception exception) {
            return;
        }
        PackageInfo packageInfo = \u64cd\u76d83.\u4e2d\u53f0;
        object.getClass();
        \u8fb9\u754c.\u8d4b\u80fd(packageInfo);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8fed\u4ee3(String var0, String var1_1) {
        try {
            \u8fb9\u754c.\u6293\u624b.getClass();
        }
        catch (Exception v0) {
            return;
        }
        {
            var2_2 /* !! */  = (\u64cd\u76d8)\u8fb9\u754c.\u4e2d\u53f0.get(var0);
            if (var2_2 /* !! */  != null) ** GOTO lbl9
        }
        {
            var2_2 /* !! */  = (\u5934\u90e8)\u8fb9\u754c.\u95ed\u73af.get(var0);
lbl9:
            // 2 sources

            if (var2_2 /* !! */  == null) ** GOTO lbl-1000
            var2_2 /* !! */ .\u6293\u624b.add(var1_1);
        }
        ** GOTO lbl25
lbl-1000:
        // 1 sources

        {
            v1 = \u8fb9\u754c.\u95ed\u73af;
            v2 = var0;
        }
        var2_2 /* !! */  = v3;
        {
            v4 = var0;
        }
        var3_3 = v5;
        {
            v5 = new \u5dee\u5f02\u5316(var1_1);
            v3 = new \u5934\u90e8(v4, var3_3);
            v1.put(v2, var2_2 /* !! */ );
        }
        {
            \u683c\u5c40.\u6293\u624b.getClass();
        }
        {
            \u683c\u5c40.\u5e73\u53f0();
lbl25:
            // 2 sources

            var0 = \u6253\u78e8.\u8d4b\u80fd(\u798f\u62a5.\u8d4b\u80fd, new String[]{var0, var1_1});
        }
        {
            if (var0.mkdirs() == false) return;
            \u8f6c\u5316.\u8d4b\u80fd((File)var0);
            return;
        }
    }

    public static final void \u54cd\u5e94() {
        ConditionVariable conditionVariable;
        try {
            ConditionVariable conditionVariable2 = \u843d\u5730;
            conditionVariable = conditionVariable2;
            conditionVariable2.close();
            \u4e2d\u53f0.clear();
            \u95ed\u73af.clear();
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = \u6f0f\u6597;
            \u6241\u5e73\u53162.\u4e2d\u53f0 = 0;
            \u6241\u5e73\u53162.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
            \u6241\u5e73\u53162.\u6293\u624b = \u4e0b\u6c89.\u4e2d\u53f0;
            \u6293\u624b.getClass();
        }
        catch (Throwable throwable) {
            \u843d\u5730.open();
            return;
        }
        \u8fb9\u754c.\u540c\u6b65();
        conditionVariable.open();
    }

    public static final void \u6293\u624b(List object) {
        object = object.iterator();
        while (object.hasNext()) {
            \u64cd\u76d8 \u64cd\u76d82;
            PackageManager.ComponentEnabledSetting componentEnabledSetting = (PackageManager.ComponentEnabledSetting)object.next();
            ComponentName componentName = componentEnabledSetting.getComponentName();
            if (componentName == null || (\u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(componentName.getPackageName())) == null) continue;
            \u64cd\u76d8 \u64cd\u76d83 = \u64cd\u76d82;
            int n = componentEnabledSetting.getEnabledState();
            \u64cd\u76d83.\u6c89\u6dc0.\u8d4b\u80fd(componentName.getClassName(), n);
            \u64cd\u76d83.\u6c89\u6dc0.\u6293\u624b();
        }
    }

    public static final void \u8d4b\u80fd(\u64cd\u76d8 \u64cd\u76d82, ComponentName componentName, int n) {
        \u64cd\u76d8 \u64cd\u76d83 = \u64cd\u76d82;
        \u64cd\u76d83.\u6c89\u6dc0.\u8d4b\u80fd(componentName.getClassName(), n);
        \u64cd\u76d83.\u6c89\u6dc0.\u6293\u624b();
    }

    static {
        new Thread(\u8fb9\u754c::\u5e73\u53f0).start();
        \u6f0f\u6597 = new \u6241\u5e73\u5316(0);
    }

    public static void \u5012\u903c(String string) {
        \u964d\u7ea7.\u6293\u624b.execute(() -> \u8fb9\u754c.\u8d4b\u80fd(string, (\u64cd\u76d8)\u4e2d\u53f0.remove(string)));
    }

    public static void \u5347\u7ea7(String string) {
        String string2;
        try {
            String string3 = string;
            string2 = string3;
            \u8fb9\u754c.\u5012\u903c(string3);
        }
        catch (Exception exception) {
            return;
        }
        Runnable runnable = () -> \u8fb9\u754c.\u4ea4\u4ed8(string2);
        ExecutorService executorService = \u964d\u7ea7.\u6293\u624b;
        executorService.execute(runnable);
        executorService.execute(() -> \u8fb9\u754c.\u805a\u7126(string));
        \u5934\u90e8 cfr_ignored_0 = (\u5934\u90e8)\u95ed\u73af.remove(string);
        \u683c\u5c40.\u6293\u624b.getClass();
        \u683c\u5c40.\u5e73\u53f0();
    }

    public static void \u540c\u6b65(String string, String string2) {
        \u964d\u7ea7.\u8d4b\u80fd.execute(() -> \u8fb9\u754c.\u5bf9\u9f50(string, string2));
    }

    /*
     * Exception decompiling
     */
    public static void \u5bf9\u9f50() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 16[TRYBLOCK] [16 : 147->151)] java.lang.Exception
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

    /*
     * Exception decompiling
     */
    public static void \u540c\u6b65() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 7[TRYBLOCK] [7 : 83->88)] java.lang.Exception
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

    public static ComponentInfo \u6f0f\u6597(ComponentName object) {
        block5: {
            block4: {
                \u64cd\u76d8 \u64cd\u76d82;
                try {
                    \u64cd\u76d82 = (\u64cd\u76d8)\u4e2d\u53f0.get(object.getPackageName());
                    if (\u64cd\u76d82 == null) break block4;
                }
                catch (Exception exception) {}
                ComponentName componentName = object;
                object = \u64cd\u76d82.\u6f0f\u6597;
                return (ComponentInfo)object.\u8d4b\u80fd.\u8d4b\u80fd(componentName.getClassName().hashCode());
                break block5;
            }
            return null;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static List \u8d4b\u80fd(Intent intent, String string, int n, Function2 object, Function4 function4) {
        Object object2;
        ArrayList<String> arrayList;
        block15: {
            block16: {
                block14: {
                    ArrayList<String> arrayList2;
                    arrayList = arrayList2;
                    arrayList2 = new ArrayList<String>();
                    try {
                        object2 = intent.getComponent();
                        if (object2 != null) break block14;
                        object2 = intent.getSelector();
                        object2 = object2 != null ? object2.getComponent() : null;
                    }
                    catch (Exception exception) {
                        return arrayList;
                    }
                }
                if (object2 != null) {
                    ResolveInfo resolveInfo;
                    ComponentName componentName = object2;
                    \u6293\u624b.getClass();
                    intent = \u8fb9\u754c.\u6f0f\u6597(componentName);
                    if (intent == null) return arrayList;
                    ArrayList<String> arrayList3 = arrayList;
                    ArrayList<String> arrayList4 = arrayList3;
                    ArrayList<String> arrayList5 = arrayList3;
                    Object object3 = object;
                    string = resolveInfo;
                    resolveInfo = new ResolveInfo();
                    object3.invoke((Object)string, (Object)intent);
                    arrayList4.add(string);
                    return arrayList5;
                }
                object = intent.getPackage();
                if (object == null) break block15;
                object = (\u64cd\u76d8)\u4e2d\u53f0.get(object);
                if (object != null) break block16;
                return arrayList;
            }
            \u6d41\u5931 \u6d41\u59312 = ((\u64cd\u76d8)object).\u843d\u5730;
            object = n;
            return (List)function4.invoke((Object)\u6d41\u59312, (Object)intent, (Object)string, object);
        }
        object = \u4e2d\u53f0.values().iterator();
        while (object.hasNext()) {
            object2 = ((\u64cd\u76d8)object.next()).\u843d\u5730;
            Integer n2 = n;
            arrayList.addAll((Collection)function4.invoke(object2, (Object)intent, (Object)string, (Object)n2));
        }
        return arrayList;
    }

    /*
     * Exception decompiling
     */
    public static void \u8d4b\u80fd(PackageInfo var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 13[TRYBLOCK] [13 : 126->130)] java.lang.Exception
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

    /*
     * Exception decompiling
     */
    public static void \u6293\u624b(PackageInfo var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 12[TRYBLOCK] [12 : 111->115)] java.lang.Exception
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
}

