/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.system.Os
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.system.Os;
import java.io.File;
import java.nio.file.Files;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u62bd\u8c61;

public final class \u8f6c\u5316 {
    public static final Function1 \u8d4b\u80fd = \u62bd\u8c61.\u843d\u5730 ? \u8f6c\u5316::\u95ed\u73af : \u8f6c\u5316::\u843d\u5730;

    public static boolean \u8d4b\u80fd(String string, String string2) {
        try {
            Os.symlink((String)string, (String)string2);
            return true;
        }
        catch (Exception exception) {
            return false;
        }
    }

    public static final boolean \u95ed\u73af(File file) {
        if (Files.isSymbolicLink(file.toPath())) {
            return file.delete();
        }
        return \u8f6c\u5316.\u4e2d\u53f0(file);
    }

    public static final boolean \u843d\u5730(File file) {
        if (Intrinsics.areEqual((Object)file.getCanonicalPath(), (Object)file.getAbsolutePath())) {
            return \u8f6c\u5316.\u4e2d\u53f0(file);
        }
        return file.delete() || \u8f6c\u5316.\u4e2d\u53f0(file.getCanonicalFile());
        {
        }
    }

    public static void \u8d4b\u80fd(File file) {
        try {
            Os.chmod((String)file.getAbsolutePath(), (int)493);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    /*
     * Exception decompiling
     */
    public static void \u6293\u624b(File var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 7[TRYBLOCK] [7 : 59->66)] java.lang.Exception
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
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Lifted jumps to return sites
     */
    public static boolean \u4e2d\u53f0(File var0) {
        try {
            if (!var0.exists()) {
                return true;
            }
            if (!var0.isDirectory()) {
                return var0.delete();
            }
            var1_1 = var0.listFiles();
            if (var1_1 == null) return var0.delete();
            if (var1_1.length == 0) return var0.delete();
            var2_2 = 0;
            var3_3 = var1_1.length;
        }
        catch (Exception v0) {
            return false;
        }
        while (var2_2 < var3_3) {
            block12: {
                var4_4 = var1_1[var2_2];
                {
                    if (!var4_4.isFile()) ** GOTO lbl-1000
                    if (var4_4.delete()) break block12;
                    "Delete file " + var4_4 + " failed.";
                }
                return false;
lbl-1000:
                // 1 sources

                {
                    if (!var4_4.isDirectory()) ** GOTO lbl-1000
                    if (((Boolean)\u8f6c\u5316.\u8d4b\u80fd.invoke((Object)var4_4)).booleanValue()) break block12;
                    "Delete directory " + var4_4 + " failed.";
                }
                return false;
lbl-1000:
                // 1 sources

                {
                    v1 = var4_4;
                    v2 = v1;
                    "File " + v1 + " is not file, wtf?";
                }
                {
                    v2.delete();
                }
            }
            ++var2_2;
        }
        return var0.delete();
    }
}

