/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.IBinder;
import top.bienvenido.date_24323.\u5f39\u7a97;
import top.bienvenido.date_24323.\u81f4\u656c;

public final class \u75d2\u70b9
extends \u81f4\u656c {
    public static final \u75d2\u70b9 \u6293\u624b = new \u75d2\u70b9();
    public static final \u5f39\u7a97 \u4e2d\u53f0 = new \u5f39\u7a97("");

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    @Override
    public final void \u6293\u624b(Uri uri, IBinder iBinder, boolean bl) {
        if (iBinder == null) return;
        if (uri == null) {
            return;
        }
        \u5f39\u7a97 \u5f39\u7a972 = \u4e2d\u53f0;
        {
            catch (Exception exception) {
                return;
            }
        }
        \u5f39\u7a972.\u8d4b\u80fd(uri, 0, iBinder, bl);
        // MONITOREXIT : \u5f39\u7a972
        return;
        catch (Throwable throwable) {
            // MONITOREXIT : \u5f39\u7a972
            throw throwable;
        }
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    @Override
    public final void \u843d\u5730(IBinder iBinder) {
        if (iBinder == null) {
            return;
        }
        \u5f39\u7a97 \u5f39\u7a972 = \u4e2d\u53f0;
        {
            catch (Exception exception) {
                return;
            }
        }
        \u5f39\u7a972.\u8d4b\u80fd(iBinder);
        // MONITOREXIT : \u5f39\u7a972
        return;
        catch (Throwable throwable) {
            // MONITOREXIT : \u5f39\u7a972
            throw throwable;
        }
    }

    /*
     * Exception decompiling
     */
    @Override
    public final void \u8d4b\u80fd(Uri var1_1, IBinder var2_2, boolean var3_3) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 13[TRYBLOCK] [20 : 111->132)] java.lang.Throwable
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

