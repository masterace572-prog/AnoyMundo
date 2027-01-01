/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.functions.Function4
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import java.lang.reflect.Method;
import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public abstract class \u62a2\u54c1\u7c7b
extends \u89e6\u8fbe {
    public static final List \u8d4b\u80fd(\u62a2\u54c1\u7c7b \u62a2\u54c1\u7c7b2, Object object, Object[] object2, \u94f8\u9020 \u94f8\u90202) {
        \u62a2\u54c1\u7c7b2 = \u62a2\u54c1\u7c7b2.\u6293\u624b();
        if ((object = object instanceof Intent ? (Intent)object : null) == null) {
            return null;
        }
        Object object3 = object2[1];
        object3 = object3 != null ? object3.toString() : null;
        object2 = object2[2];
        object2 = object2 instanceof Number ? ((Number)object2).intValue() : 0;
        return (List)\u62a2\u54c1\u7c7b2.invoke(\u94f8\u90202, object, object3, object2);
    }

    public abstract Function4 \u6293\u624b();

    public abstract Function1 \u8d4b\u80fd();

    /*
     * Exception decompiling
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 3[TRYBLOCK] [3 : 41->46)] java.lang.Exception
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

