/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager
 *  android.content.pm.PackageParser
 *  android.content.pm.PackageParser$SigningDetails
 *  android.content.pm.Signature
 *  android.content.pm.SigningDetails
 *  android.content.pm.SigningInfo
 *  android.os.Build
 *  android.os.Parcel
 *  android.os.Parcelable
 *  com.android.internal.content.NativeLibraryHelper
 *  com.android.internal.content.NativeLibraryHelper$Handle
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.collections.ArraysKt
 *  kotlin.io.FilesKt
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageParser;
import android.content.pm.Signature;
import android.content.pm.SigningDetails;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import com.android.internal.content.NativeLibraryHelper;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.Collection;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u4ed8\u8d39;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u64cd\u76d8;
import top.bienvenido.date_24323.\u89e6\u53ca;

public abstract class \u9884\u5224 {
    public static final PackageInfo \u8d4b\u80fd(File object, int n, PackageManager packageManager) {
        object = ((File)object).getAbsolutePath();
        if (\u62bd\u8c61.\u6f0f\u6597) {
            n |= 0x8000000;
        }
        return packageManager.getPackageArchiveInfo((String)object, n);
    }

    /*
     * Exception decompiling
     */
    public static Pair \u8d4b\u80fd(File var0, boolean var1_2) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 6[TRYBLOCK] [11, 10 : 63->64)] java.lang.Throwable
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

    public static Pair \u4e2d\u53f0(File file, boolean bl) {
        \u64cd\u76d8 \u64cd\u76d82;
        block4: {
            try {
                file = \u9884\u5224.\u6293\u624b(file, bl);
            }
            catch (Exception exception) {
                return TuplesKt.to((Object)-1, null);
            }
            \u64cd\u76d82 = (\u64cd\u76d8)file.getSecond();
            if (\u64cd\u76d82 != null) break block4;
            return file;
        }
        \u9884\u5224.\u8d4b\u80fd(\u64cd\u76d82);
        return TuplesKt.to((Object)1, (Object)\u64cd\u76d82);
    }

    public static String[] \u8d4b\u80fd() {
        if (\u89e6\u53ca.\u8d4b\u80fd) {
            return Build.SUPPORTED_64_BIT_ABIS;
        }
        String[] stringArray = Build.SUPPORTED_32_BIT_ABIS;
        if (Build.SUPPORTED_32_BIT_ABIS.length == 0) {
            return new String[]{"armeabi-v7a", "armeabi"};
        }
        return stringArray;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static int \u8d4b\u80fd(File file, File file2) {
        try {
            file = NativeLibraryHelper.Handle.create((File)file);
        }
        catch (Throwable throwable) {
            return 0;
        }
        int n = NativeLibraryHelper.findSupportedAbi((NativeLibraryHelper.Handle)file, (String[])\u9884\u5224.\u8d4b\u80fd());
        if (n < 0) return 0;
        int n2 = n;
        NativeLibraryHelper.copyNativeBinaries((NativeLibraryHelper.Handle)file, (File)file2, (String)\u9884\u5224.\u8d4b\u80fd()[n]);
        return n2;
    }

    /*
     * Exception decompiling
     */
    public static Pair \u6293\u624b(File var0, boolean var1_1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 2[TRYBLOCK] [2 : 24->27)] java.lang.Throwable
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

    public static void \u8d4b\u80fd(\u64cd\u76d8 \u64cd\u76d82) {
        \u64cd\u76d8 \u64cd\u76d83;
        try {
            \u64cd\u76d83 = \u64cd\u76d82;
        }
        catch (Exception exception) {
            return;
        }
        String string = \u64cd\u76d83.\u8d4b\u80fd;
        File file = \u6253\u78e8.\u8d4b\u80fd(\u89e6\u53ca.\u6293\u624b, string, "installation.bin");
        Parcel parcel = Parcel.obtain();
        int n = 0;
        parcel.writeParcelable((Parcelable)\u64cd\u76d82.\u4e2d\u53f0, n);
        byte[] byArray = parcel.marshall();
        parcel.recycle();
        FilesKt.writeBytes((File)file, (byte[])byArray);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static PackageInfo \u8d4b\u80fd(File var0) {
        block28: {
            block30: {
                block27: {
                    block26: {
                        block25: {
                            var1_1 = v0;
                            try {
                                v0 = new PackageInfo();
                            }
                            catch (Throwable v1) {
                                return null;
                            }
                            var0 = new PackageParser().parsePackage(var0, 0);
                            var2_2 = var0.packageName;
                            v0.packageName = var2_2;
                            v0.lastUpdateTime = System.currentTimeMillis();
                            v0.firstInstallTime = System.currentTimeMillis();
                            v0.applicationInfo = var0.applicationInfo;
                            if (!\u62bd\u8c61.\u8d4b\u80fd) break block25;
                            v2 = var1_1;
                            v2.baseRevisionCode = var0.baseRevisionCode;
                            v2.splitRevisionCodes = \u4e0b\u6c89.\u8d4b\u80fd;
                        }
                        var3_3 = \u62bd\u8c61.\u6f0f\u6597;
                        if (var3_3 == 0) break block26;
                        v3 = var1_1;
                        v4 = var0;
                        var4_5 = v4.mVersionCodeMajor;
                        var5_8 = v4.mVersionCode;
                        v3.setLongVersionCode((long)var4_5 << 32 | (long)var5_8 & 0xFFFFFFFFL);
                    }
                    var1_1.versionCode = var0.mVersionCode;
                    v5 = var1_1;
                    var1_1.splitNames = \u4e0b\u6c89.\u95ed\u73af;
                    var1_1.versionName = var0.mVersionName;
                    var1_1.sharedUserLabel = var0.mSharedUserLabel;
                    var1_1.sharedUserId = var0.mSharedUserId;
                    v5.installLocation = var0.installLocation;
                    v5.gids = \u4e0b\u6c89.\u8d4b\u80fd;
                    if (ArraysKt.contains((int[])\u4ed8\u8d39.\u6293\u624b, (int)var2_2.hashCode()) || Intrinsics.areEqual((Object)var0.mSigningDetails, (Object)PackageParser.SigningDetails.UNKNOWN)) break block27;
                    if (var3_3 != 0) {
                        var0 = var0.mSigningDetails;
                        v6 /* !! */  = TuplesKt.to((Object)var0.signatures, (Object)var0.signatureSchemeVersion);
                    } else {
                        v6 /* !! */  = TuplesKt.to((Object)var0.mSignatures, (Object)0);
                    }
                    ** GOTO lbl55
                    {
                        catch (Throwable v7) {
                            return var1_1;
                        }
                    }
                }
                var0 = v8;
                v8 = new Signature("308204433082032ba003020102020900c2e08746644a308d300d06092a864886f70d01010405003074310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e205669657731143012060355040a130b476f6f676c6520496e632e3110300e060355040b1307416e64726f69643110300e06035504031307416e64726f6964301e170d3038303832313233313333345a170d3336303130373233313333345a3074310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e205669657731143012060355040a130b476f6f676c6520496e632e3110300e060355040b1307416e64726f69643110300e06035504031307416e64726f696430820120300d06092a864886f70d01010105000382010d00308201080282010100ab562e00d83ba208ae0a966f124e29da11f2ab56d08f58e2cca91303e9b754d372f640a71b1dcb130967624e4656a7776a92193db2e5bfb724a91e77188b0e6a47a43b33d9609b77183145ccdf7b2e586674c9e1565b1f4c6a5955bff251a63dabf9c55c27222252e875e4f8154a645f897168c0b1bfc612eabf785769bb34aa7984dc7e2ea2764cae8307d8c17154d7ee5f64a51a44a602c249054157dc02cd5f5c0e55fbef8519fbe327f0b1511692c5a06f19d18385f5c4dbc2d6b93f68cc2979c70e18ab93866b3bd5db8999552a0e3b4c99df58fb918bedc182ba35e003c1b4b10dd244a8ee24fffd333872ab5221985edab0fc0d0b145b6aa192858e79020103a381d93081d6301d0603551d0e04160414c77d8cc2211756259a7fd382df6be398e4d786a53081a60603551d2304819e30819b8014c77d8cc2211756259a7fd382df6be398e4d786a5a178a4763074310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e205669657731143012060355040a130b476f6f676c6520496e632e3110300e060355040b1307416e64726f69643110300e06035504031307416e64726f6964820900c2e08746644a308d300c0603551d13040530030101ff300d06092a864886f70d010104050003820101006dd252ceef85302c360aaace939bcff2cca904bb5d7a1661f8ae46b2994204d0ff4a68c7ed1a531ec4595a623ce60763b167297a7ae35712c407f208f0cb109429124d7b106219c084ca3eb3f9ad5fb871ef92269a8be28bf16d44c8d9a08e6cb2f005bb3fe2cb96447e868e731076ad45b33f6009ea19c161e62641aa99271dfd5228c5c587875ddb7f452758d661f6cc0cccb7352e424cc4365c523532f7325137593c4ae341f4db41edda0d0b1071a7c440f0fe9ea01cb627ca674369d084bd2fd911ff06cdbf2cfa10dc0f893ae35762919048c7efc64c7144178342f70581c9de573af55b390dd7fdb9418631895d5f759f30112687ff621410c069308a");
                v6 /* !! */  = var0 = TuplesKt.to((Object)new Signature[]{var0}, (Object)2);
lbl55:
                // 3 sources

                if (var3_3 == 0) break block28;
                if (!\u62bd\u8c61.\u5bf9\u9f50) ** GOTO lbl-1000
                v9 = var0;
                var3_3 = ((Number)v9.getSecond()).intValue();
                var4_6 = ArraysKt.asList((Object[])((Object[])v9.getFirst()));
                var5_9 = (Signature[])v9.getFirst();
                var6_10 = v10;
                v10 = new ArrayList<PublicKey>(var5_9.length);
                var8_12 = var5_9.length;
lbl-1000:
                // 1 sources

                {
                    block29: {
                        block31: {
                            var2_2 = SigningInfo.class;
                            var3_3 = \u62bd\u8c61.\u54cd\u5e94;
                            if (var3_3 == 0) ** GOTO lbl72
                            v11 = SigningDetails.class;
                            break block31;
lbl72:
                            // 1 sources

                            v11 = PackageParser.SigningDetails.class;
                        }
                        var4_7 = v11;
                        v12 = var3_3;
                        v13 = var2_2;
                        v14 = new Class[1];
                        var2_2 = v14;
                        v14[0] = var4_7;
                        var2_2 = v13.getDeclaredConstructor((Class<?>)var2_2);
                        var2_2.setAccessible(true);
                        if (v12 == 0) break block29;
                        var3_4 = v15;
                        v15 = new SigningDetails((Signature[])var0.getFirst(), ((Number)var0.getSecond()).intValue());
                        ** GOTO lbl93
                    }
                    var3_4 = v16;
                    v16 = new PackageParser.SigningDetails((Signature[])var0.getFirst(), ((Number)var0.getSecond()).intValue());
lbl93:
                    // 2 sources

                    var2_2 = (SigningInfo)var2_2.newInstance(new Object[]{var3_4});
                    break block30;
                    for (var7_11 = 0; var7_11 < var8_12; ++var7_11) {
                        var9_13 = var5_9[var7_11].toByteArray();
                        var6_10.add(CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(var9_13)).getPublicKey());
                    }
                    var2_2 = new SigningInfo(var3_3, (Collection)var4_6, var6_10, null);
                }
            }
            var1_1.signingInfo = var2_2;
        }
        var1_1.signatures = (Signature[])var0.getFirst();
        return var1_1;
    }
}

