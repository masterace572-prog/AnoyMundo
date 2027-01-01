/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageParser$Component
 *  android.content.pm.SharedLibraryInfo
 *  kotlin.jvm.functions.Function1
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageParser;
import android.content.pm.SharedLibraryInfo;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u51b7\u542f\u52a8;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u64cd\u76d8;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u8fd4\u4f63;

public final class \u8fdb\u5316 {
    public static final \u8fdb\u5316 \u8d4b\u80fd = new \u8fdb\u5316();

    /*
     * Exception decompiling
     */
    public static void \u8d4b\u80fd(\u64cd\u76d8 var0, int var1_1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 39[TRYBLOCK] [39 : 606->611)] java.lang.Throwable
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

    public static void \u8d4b\u80fd(ApplicationInfo applicationInfo) {
        if (\u62bd\u8c61.\u6c89\u6dc0) {
            String[] stringArray;
            if (\u62bd\u8c61.\u7ed9\u5230) {
                String[] stringArray2 = new String[2];
                stringArray = stringArray2;
                stringArray2[0] = "/system/framework/org.apache.http.legacy.jar";
                stringArray2[1] = "/system/framework/android.test.base.jar";
            } else {
                String[] stringArray3 = new String[1];
                stringArray = stringArray3;
                stringArray3[0] = "/system/framework/org.apache.http.legacy.jar";
            }
            \u8d77\u98de \u8d77\u98de2 = \u51b7\u542f\u52a8.\u8d4b\u80fd;
            List list = (List)\u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(applicationInfo);
            if (list == null) {
                ArrayList arrayList;
                list = arrayList;
                arrayList = new ArrayList(stringArray.length);
                \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd((Object)applicationInfo, (Object)list);
            }
            for (String string : stringArray) {
                SharedLibraryInfo sharedLibraryInfo = (SharedLibraryInfo)\u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(SharedLibraryInfo.class);
                \u51b7\u542f\u52a8.\u6c89\u6dc0.\u6293\u624b.\u8d4b\u80fd((Object)sharedLibraryInfo, (Object)string);
                list.add(sharedLibraryInfo);
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void \u8d4b\u80fd(ApplicationInfo applicationInfo, ApplicationInfo object) {
        String string;
        Object object2;
        block10: {
            block8: {
                block9: {
                    try {
                        object2 = object.dataDir;
                        applicationInfo.dataDir = object2;
                        if (\u62bd\u8c61.\u4e2d\u53f0) {
                            applicationInfo.deviceProtectedDataDir = object2;
                            \u51b7\u542f\u52a8.\u7ed9\u5230.\u8d4b\u80fd((Object)applicationInfo, object2);
                        }
                        if (\u62bd\u8c61.\u843d\u5730) {
                            applicationInfo.splitNames = object.splitNames;
                        }
                        if (\u62bd\u8c61.\u6f0f\u6597 && (applicationInfo.flags & 0x8000000) != 0) {
                            object2 = 0;
                            \u51b7\u542f\u52a8.\u6f0f\u6597.\u6293\u624b.\u8d4b\u80fd((Object)applicationInfo, object2);
                        }
                        applicationInfo.sharedLibraryFiles = object.sharedLibraryFiles;
                        \u8fdb\u5316.\u8d4b\u80fd(applicationInfo);
                        object2 = object.processName;
                        if (object2 == null) break block8;
                    }
                    catch (Exception exception) {
                        return;
                    }
                    if (((String)object2).length() != 0) break block9;
                    break block8;
                }
                string = object.processName;
                break block10;
            }
            string = applicationInfo.packageName;
        }
        object2 = string;
        Object object3 = object;
        Object object4 = object;
        applicationInfo.processName = object2;
        applicationInfo.nativeLibraryDir = object.nativeLibraryDir;
        applicationInfo.sourceDir = object.sourceDir;
        applicationInfo.publicSourceDir = object.publicSourceDir;
        \u8d77\u98de \u8d77\u98de2 = \u51b7\u542f\u52a8.\u6293\u624b;
        object2 = \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd(object);
        \u8d77\u98de2.\u6293\u624b.\u8d4b\u80fd((Object)applicationInfo, object2);
        \u8d77\u98de \u8d77\u98de3 = \u51b7\u542f\u52a8.\u4e2d\u53f0;
        object2 = \u8d77\u98de3.\u6293\u624b.\u8d4b\u80fd(object);
        \u8d77\u98de3.\u6293\u624b.\u8d4b\u80fd((Object)applicationInfo, object2);
        \u8d77\u98de \u8d77\u98de4 = \u51b7\u542f\u52a8.\u95ed\u73af;
        object = \u8d77\u98de4.\u6293\u624b.\u8d4b\u80fd(object);
        \u8d77\u98de4.\u6293\u624b.\u8d4b\u80fd((Object)applicationInfo, object);
        applicationInfo.splitSourceDirs = object4.splitSourceDirs;
        applicationInfo.splitPublicSourceDirs = object3.splitPublicSourceDirs;
    }

    public static int \u8d4b\u80fd(String string) {
        int n = string.length();
        int n2 = 0;
        int n3 = 0;
        while (n3 < n) {
            int n4 = n3++;
            n2 *= 31;
            n2 = n4 * 31 + n2;
            n2 = string.charAt(n4) * 31 + n2;
        }
        return Math.abs(n2);
    }

    public static void \u8d4b\u80fd(ComponentInfo componentInfo, ApplicationInfo applicationInfo) {
        String string;
        if (componentInfo.packageName == null) {
            componentInfo.packageName = applicationInfo.packageName;
        }
        if ((string = componentInfo.processName) == null || string.length() == 0) {
            string = applicationInfo.processName;
            if (string == null || string.length() == 0) {
                string = applicationInfo.packageName;
            }
            componentInfo.processName = string;
        }
        componentInfo.applicationInfo = applicationInfo;
        string = componentInfo.name;
        if (string != null && StringsKt.startsWith$default((CharSequence)string, (char)'.', (boolean)false, (int)2, null)) {
            componentInfo.name = applicationInfo.packageName + componentInfo.name;
            return;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ComponentInfo[] \u8d4b\u80fd(ArrayList iterator, \u8fd4\u4f63 \u8fd4\u4f632, ApplicationInfo applicationInfo, Function1 function1, Function1 function12) {
        ArrayList<ComponentInfo> arrayList;
        if (iterator.isEmpty()) {
            return null;
        }
        ArrayList<ComponentInfo> arrayList2 = arrayList;
        arrayList = new ArrayList<ComponentInfo>(iterator.size());
        try {
            iterator = iterator.iterator();
            while (iterator.hasNext()) {
                Object object = (PackageParser.Component)iterator.next();
                ComponentInfo componentInfo = (ComponentInfo)function1.invoke(object);
                \u8fdb\u5316.\u8d4b\u80fd(componentInfo, applicationInfo);
                componentInfo.metaData = ((PackageParser.Component)object).metaData;
                object = componentInfo.name;
                \u8fd4\u4f632.\u8d4b\u80fd.\u8d4b\u80fd(((String)object).hashCode(), componentInfo);
                arrayList2.add(componentInfo);
            }
        }
        catch (Exception exception) {}
        {
            continue;
            return (ComponentInfo[])function12.invoke(arrayList2);
        }
        return (ComponentInfo[])function12.invoke(arrayList2);
    }

    public final PackageInfo \u8d4b\u80fd(PackageInfo packageInfo, int n) {
        long l;
        PackageInfo packageInfo2;
        \u8fdb\u5316 \u8fdb\u53162 = packageInfo2;
        packageInfo2 = new PackageInfo();
        ((PackageInfo)\u8fdb\u53162).lastUpdateTime = l = packageInfo.lastUpdateTime;
        ((PackageInfo)\u8fdb\u53162).firstInstallTime = l = packageInfo.firstInstallTime;
        ((PackageInfo)\u8fdb\u53162).reqFeatures = packageInfo.reqFeatures;
        ((PackageInfo)\u8fdb\u53162).featureGroups = packageInfo.featureGroups;
        ((PackageInfo)\u8fdb\u53162).packageName = packageInfo.packageName;
        ((PackageInfo)\u8fdb\u53162).splitNames = packageInfo.splitNames;
        ((PackageInfo)\u8fdb\u53162).versionName = packageInfo.versionName;
        ((PackageInfo)\u8fdb\u53162).sharedUserId = packageInfo.sharedUserId;
        ((PackageInfo)\u8fdb\u53162).applicationInfo = packageInfo.applicationInfo;
        ((PackageInfo)\u8fdb\u53162).sharedUserLabel = packageInfo.sharedUserLabel;
        ((PackageInfo)\u8fdb\u53162).installLocation = packageInfo.installLocation;
        if (\u62bd\u8c61.\u8d4b\u80fd) {
            ((PackageInfo)\u8fdb\u53162).baseRevisionCode = packageInfo.baseRevisionCode;
            ((PackageInfo)\u8fdb\u53162).splitRevisionCodes = packageInfo.splitRevisionCodes;
        }
        if (\u62bd\u8c61.\u6f0f\u6597) {
            l = packageInfo.getLongVersionCode();
            \u8fdb\u53162.setLongVersionCode(l);
            if ((n & 0x8000000) != 0) {
                ((PackageInfo)\u8fdb\u53162).signingInfo = packageInfo.signingInfo;
            }
        } else {
            ((PackageInfo)\u8fdb\u53162).versionCode = packageInfo.versionCode;
        }
        if (\u62bd\u8c61.\u5e73\u53f0) {
            ((PackageInfo)\u8fdb\u53162).attributions = packageInfo.attributions;
        }
        if ((n & 1) != 0) {
            ((PackageInfo)\u8fdb\u53162).activities = packageInfo.activities;
        }
        if ((n & 2) != 0) {
            ((PackageInfo)\u8fdb\u53162).receivers = packageInfo.receivers;
        }
        if ((n & 8) != 0) {
            ((PackageInfo)\u8fdb\u53162).providers = packageInfo.providers;
        }
        if ((n & 4) != 0) {
            ((PackageInfo)\u8fdb\u53162).services = packageInfo.services;
        }
        if ((n & 0x1000) != 0) {
            ((PackageInfo)\u8fdb\u53162).permissions = packageInfo.permissions;
            ((PackageInfo)\u8fdb\u53162).requestedPermissions = packageInfo.requestedPermissions;
            ((PackageInfo)\u8fdb\u53162).requestedPermissionsFlags = packageInfo.requestedPermissionsFlags;
        }
        if ((n & 0x4000) != 0) {
            ((PackageInfo)\u8fdb\u53162).configPreferences = packageInfo.configPreferences;
        }
        if ((n & 0x10) != 0) {
            ((PackageInfo)\u8fdb\u53162).instrumentation = packageInfo.instrumentation;
        }
        if ((n & 0x100) != 0) {
            ((PackageInfo)\u8fdb\u53162).gids = packageInfo.gids;
        }
        if ((n & 0x40) != 0) {
            ((PackageInfo)\u8fdb\u53162).signatures = packageInfo.signatures;
            return \u8fdb\u53162;
        }
        return \u8fdb\u53162;
    }
}

