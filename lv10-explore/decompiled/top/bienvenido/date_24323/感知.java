/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u81ea\u6d3d;

public final class \u611f\u77e5
implements Function2 {
    public final /* synthetic */ \u81ea\u6d3d \u8d4b\u80fd;
    public final /* synthetic */ \u81ea\u6d3d \u6293\u624b;
    public final /* synthetic */ \u81ea\u6d3d \u4e2d\u53f0;

    public \u611f\u77e5(\u81ea\u6d3d \u81ea\u6d3d2, \u81ea\u6d3d \u81ea\u6d3d3, \u81ea\u6d3d \u81ea\u6d3d4) {
        this.\u8d4b\u80fd = \u81ea\u6d3d2;
        this.\u6293\u624b = \u81ea\u6d3d3;
        this.\u4e2d\u53f0 = \u81ea\u6d3d4;
    }

    public static final Unit \u8d4b\u80fd(IBinder iBinder, IBinder iBinder2, \u5e03\u5c40 \u5e03\u5c402) {
        \u5e03\u5c402.\u8d4b\u80fd(iBinder, iBinder2);
        return Unit.INSTANCE;
    }

    public static final void \u8d4b\u80fd(IBinder iBinder, IBinder iBinder2) {
        \u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u611f\u77e5.\u8d4b\u80fd(iBinder, iBinder2, arg_0));
    }

    /*
     * Exception decompiling
     */
    public final void \u8d4b\u80fd(Object var1_1, IBinder var2_2) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 7[TRYBLOCK] [7 : 102->141)] java.lang.Exception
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

