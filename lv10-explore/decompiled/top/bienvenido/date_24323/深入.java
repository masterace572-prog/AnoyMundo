/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ComponentInfo
 *  android.os.Parcel
 *  kotlin.io.FilesKt
 */
package top.bienvenido.date_24323;

import android.content.pm.ComponentInfo;
import android.os.Parcel;
import java.io.File;
import java.util.Arrays;
import kotlin.io.FilesKt;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u64cd\u76d8;
import top.bienvenido.date_24323.\u6f14\u7ece;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u89e6\u53ca;

public final class \u6df1\u5165 {
    public final \u64cd\u76d8 \u8d4b\u80fd;
    public final \u6f14\u7ece \u6293\u624b;

    public \u6df1\u5165(\u64cd\u76d8 \u64cd\u76d82) {
        \u6f14\u7ece \u6f14\u7ece2;
        ((\u6df1\u5165)((Object)\u6f14\u7ece3)).\u8d4b\u80fd = \u64cd\u76d82;
        \u6f14\u7ece \u6f14\u7ece3 = \u6f14\u7ece2;
        \u6f14\u7ece2 = new \u6f14\u7ece();
        v1.\u6293\u624b = \u6f14\u7ece3;
    }

    /*
     * Exception decompiling
     */
    public final void \u8d4b\u80fd() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 16[TRYBLOCK] [16 : 177->187)] java.lang.Exception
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

    public final void \u6293\u624b() {
        int n;
        \u6f14\u7ece \u6f14\u7ece2;
        \u6df1\u5165 \u6df1\u51652;
        \u6df1\u5165 \u6df1\u51653;
        try {
            \u6df1\u5165 \u6df1\u51654 = this;
            \u6df1\u51653 = \u6df1\u51654;
            \u6df1\u51652 = \u6df1\u51654;
            \u6f14\u7ece \u6f14\u7ece3 = \u6df1\u51654.\u6293\u624b;
            \u6f14\u7ece2 = \u6f14\u7ece3;
            n = \u6f14\u7ece3.\u4e2d\u53f0;
        }
        catch (Exception exception) {
            return;
        }
        Object object = Arrays.copyOf(\u6f14\u7ece2.\u8d4b\u80fd, n);
        int[] nArray = Arrays.copyOf(\u6df1\u51652.\u6293\u624b.\u6293\u624b, n);
        Parcel parcel = Parcel.obtain();
        parcel.writeInt(n);
        parcel.writeIntArray(object);
        parcel.writeIntArray(nArray);
        byte[] byArray = parcel.marshall();
        parcel.recycle();
        object = \u6df1\u51653.\u8d4b\u80fd.\u8d4b\u80fd;
        FilesKt.writeBytes((File)\u6253\u78e8.\u8d4b\u80fd(\u89e6\u53ca.\u6293\u624b, new String[]{object, "components.bin"}), (byte[])byArray);
    }

    public final int \u8d4b\u80fd(String string) {
        int n;
        block5: {
            String string2;
            try {
                string2 = string;
                \u6f14\u7ece \u6f14\u7ece2 = ((\u6df1\u5165)((Object)\u6f14\u7ece2)).\u6293\u624b;
            }
            catch (Exception exception) {
                return 0;
            }
            n = string2.hashCode();
            int n2 = 0;
            n = \u753b\u997c.\u8d4b\u80fd(\u6f14\u7ece2.\u8d4b\u80fd, \u6f14\u7ece2.\u4e2d\u53f0, n);
            if (n >= 0) break block5;
            return n2;
        }
        return \u6f14\u7ece2.\u6293\u624b[n];
    }

    /*
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u8d4b\u80fd(String var1_2, int var2_4) {
        block13: {
            block12: {
                try {
                    var3_5 = (ComponentInfo)this.\u8d4b\u80fd.\u6f0f\u6597.\u8d4b\u80fd.\u8d4b\u80fd(var1_2.hashCode());
                    if (var3_5 == null) {
                        return;
                    }
                    this = this.\u6293\u624b;
                    if (var2_4 != 0) break block12;
                    var1_3 = var1_2.hashCode();
                    if ((var1_3 = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, var1_3)) < 0) ** GOTO lbl30
                    v0 = this;
                    v1 = v0;
                    v2 = v0;
                    v3 = v0;
                    var4_6 = v0.\u8d4b\u80fd;
                    var5_7 = var1_3 + 1;
                }
                catch (Exception v4) {
                    return;
                }
                var6_8 = this.\u4e2d\u53f0 - var5_7;
                System.arraycopy(v0.\u8d4b\u80fd, var5_7, var4_6, var1_3, var6_8);
                var4_6 = v1.\u6293\u624b;
                v5 = var5_7;
                var5_7 = this.\u4e2d\u53f0 - var5_7;
                System.arraycopy(v1.\u6293\u624b, v5, var4_6, var1_3, var5_7);
                v6 = v2.\u4e2d\u53f0;
                v3.\u4e2d\u53f0 = v6 - 1;
lbl30:
                // 2 sources

                if (this.\u4e2d\u53f0 != 0) break block13;
                v7 = this;
                v8 = v7;
                v9 = v7;
                v7.\u4e2d\u53f0 = 0;
                this = \u4e0b\u6c89.\u8d4b\u80fd;
                v9.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
                v8.\u6293\u624b = (int[])this;
            }
            this.\u8d4b\u80fd(var1_2.hashCode(), var2_4);
        }
        var0_1 = var2_4 != 2 && var2_4 != 3;
        var3_5.enabled = var0_1;
    }
}

