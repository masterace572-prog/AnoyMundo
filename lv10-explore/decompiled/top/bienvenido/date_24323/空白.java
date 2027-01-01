/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ContentProvider
 *  android.content.Intent
 *  android.net.Uri
 *  android.os.Parcelable
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.jvm.internal.Intrinsics
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.content.ContentProvider;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcelable;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u56de\u5f52;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u7a7a\u767d {
    public static final String \u8d4b\u80fd = \u98ce\u53e3.\u6293\u624b + ".provider.stub";
    public static final \u8d77\u98de \u6293\u624b = new \u8d77\u98de("mLocalProvider");

    public static Pair \u8d4b\u80fd(Uri uri) {
        Object object;
        block14: {
            Object object2;
            block13: {
                block12: {
                    Uri uri2;
                    try {
                        uri2 = uri;
                        object = "content://" + (\u8d4b\u80fd + \u6c34\u4f4d.\u6c89\u6dc0) + "/";
                    }
                    catch (Exception exception) {
                        return null;
                    }
                    if (StringsKt.startsWith$default((String)uri2.toString(), (String)object, (boolean)false, (int)2, null)) break block12;
                    return null;
                }
                uri = Uri.parse((String)("content://" + uri.toString().substring(((String)object).length())));
                object = \u6293\u624b;
                object2 = \u6bb5\u4f4d.\u6293\u624b;
                String string = uri.getAuthority();
                Map map = \u6bb5\u4f4d.\u4e0a\u5347;
                object2.getClass();
                Constructor constructor = \u6bb5\u4f4d.\u5305\u88c5;
                object2 = \u98ce\u53e3.\u95ed\u73af;
                object2 = map.get(constructor.newInstance(string, object2));
                if (object2 != null) break block13;
                return null;
            }
            object = (ContentProvider)((\u8d77\u98de)object).\u6293\u624b.\u8d4b\u80fd(object2);
            if (object != null) break block14;
            return null;
        }
        return TuplesKt.to((Object)uri, (Object)object);
    }

    /*
     * Exception decompiling
     */
    public static Intent \u8d4b\u80fd(Intent var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 3[TRYBLOCK] [3 : 35->41)] java.lang.Exception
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
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static String \u8d4b\u80fd(String string) {
        block7: {
            Map map;
            try {
                map = \u6bb5\u4f4d.\u4e0a\u5347;
                \u6bb5\u4f4d.\u6293\u624b.getClass();
            }
            catch (Exception exception) {
                return null;
            }
            Integer n = \u98ce\u53e3.\u95ed\u73af;
            n = map.get(\u6bb5\u4f4d.\u5305\u88c5.newInstance(string, n));
            if (n == null) break block7;
            if (\u7a7a\u767d.\u6293\u624b.\u6293\u624b.\u8d4b\u80fd(n) == null) break block7;
            return \u8d4b\u80fd + \u6c34\u4f4d.\u6c89\u6dc0;
        }
        string = \u56de\u5f52.\u8d4b\u80fd(string);
        if (string.getFirst() != null) {
            return (String)string.getSecond();
        }
        if (string.getThird() == null) return null;
        return \u8d4b\u80fd + \u6c34\u4f4d.\u6c89\u6dc0;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static Uri \u6293\u624b(Uri uri) {
        String string;
        block7: {
            try {
                if (!Intrinsics.areEqual((Object)uri.getScheme(), (Object)"content")) {
                    if (!Intrinsics.areEqual((Object)uri.getScheme(), (Object)"package")) return uri;
                    if (!Intrinsics.areEqual((Object)uri.getSchemeSpecificPart(), (Object)\u6c34\u4f4d.\u6293\u624b)) return uri;
                    return Uri.fromParts((String)"package", (String)\u98ce\u53e3.\u6293\u624b, null);
                }
                string = uri.getAuthority();
                if (string == null) {
                    return uri;
                }
                string = \u7a7a\u767d.\u8d4b\u80fd(string);
                if (string != null) break block7;
                return uri;
            }
            catch (Exception exception) {
                return uri;
            }
        }
        return Uri.parse((String)("content://" + string + "/" + uri.toString().substring(10)));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(Intent intent, String string) {
        ArrayList<Uri> arrayList;
        Object object;
        block8: {
            try {
                object = intent.getExtras();
                if (object == null) return;
                object = object.get(string);
                if (!(object instanceof Uri)) break block8;
                intent.putExtra(string, (Parcelable)\u7a7a\u767d.\u6293\u624b((Uri)object));
            }
            catch (Exception exception) {
                return;
            }
            return;
        }
        if (!(object instanceof ArrayList)) return;
        Object object2 = object;
        ArrayList<Uri> arrayList2 = arrayList;
        arrayList = new ArrayList<Uri>(((ArrayList)object).size());
        object = ((ArrayList)object2).iterator();
        while (object.hasNext()) {
            arrayList2.add(\u7a7a\u767d.\u6293\u624b((Uri)object.next()));
        }
        {
            if (arrayList2.isEmpty()) return;
            intent.putExtra(string, arrayList2);
        }
    }
}

