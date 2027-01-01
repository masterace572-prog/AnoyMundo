/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.pm.ComponentInfo
 *  android.content.pm.ResolveInfo
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.pm.ComponentInfo;
import android.content.pm.ResolveInfo;
import java.io.File;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;

public abstract class \u6253\u78e8 {
    public static final ComponentName \u8d4b\u80fd(ComponentInfo object) {
        ComponentInfo componentInfo = object;
        object = componentInfo.packageName;
        return new ComponentName((String)object, componentInfo.name);
    }

    public static final boolean \u8d4b\u80fd(int n, int n2) {
        return (n & n2) == n2;
    }

    public static final File \u8d4b\u80fd(File file, String ... stringArray) {
        for (String string : stringArray) {
            File file2;
            File file3 = file2;
            file2 = new File(file, string);
            file = file3;
        }
        return file;
    }

    public static final List \u8d4b\u80fd(List list) {
        List list2 = list;
        CollectionsKt.sortWith((List)list2, (arg_0, arg_1) -> \u6253\u78e8.\u8d4b\u80fd(\u6253\u78e8::\u8d4b\u80fd, arg_0, arg_1));
        return list2;
    }

    public static final int \u8d4b\u80fd(ResolveInfo resolveInfo, ResolveInfo resolveInfo2) {
        int n = resolveInfo.priority;
        int n2 = resolveInfo2.priority;
        if (n != n2) {
            if (n > n2) {
                return -1;
            }
            return 1;
        }
        boolean bl = resolveInfo.isDefault;
        if (bl != resolveInfo2.isDefault) {
            if (bl) {
                return -1;
            }
            return 1;
        }
        return 0;
    }

    public static final int \u8d4b\u80fd(Function2 function2, Object object, Object object2) {
        return ((Number)function2.invoke(object, object2)).intValue();
    }
}

