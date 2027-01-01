/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.UserHandle
 *  android.os.storage.StorageVolume
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function3
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.os.UserHandle;
import android.os.storage.StorageVolume;
import java.io.File;
import java.lang.reflect.Method;
import kotlin.Unit;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u4f18\u5148\u7ea7
extends \u89e6\u53d1 {
    public static final \u4f18\u5148\u7ea7 \u6293\u624b = new \u4f18\u5148\u7ea7();
    public static Function3 \u4e2d\u53f0 = \u4f18\u5148\u7ea7::\u6293\u624b;

    public static final StorageVolume[] \u8d4b\u80fd(StorageVolume[] storageVolumeArray, Object object, Method method, Object[] objectArray) {
        return storageVolumeArray;
    }

    public static final StorageVolume[] \u6293\u624b(StorageVolume[] storageVolumeArray, Object object, Method method, Object[] objectArray) {
        return storageVolumeArray;
    }

    public static final Unit \u8d4b\u80fd(\u81ea\u6d3d object, StorageVolume storageVolume, StorageVolume[] storageVolumeArray, \u94f8\u9020 object2) {
        if ((object2 = object2.\u8fed\u4ee3(\u6c34\u4f4d.\u6293\u624b)) != null) {
            File file;
            \u81ea\u6d3d \u81ea\u6d3d2 = object;
            object = file;
            new File((String)object2).mkdirs();
            \u81ea\u6d3d2.\u8d4b\u80fd((Object)storageVolume, object);
            \u4e2d\u53f0 = (arg_0, arg_1, arg_2) -> \u4f18\u5148\u7ea7.\u6293\u624b(storageVolumeArray, arg_0, arg_1, arg_2);
        }
        return Unit.INSTANCE;
    }

    public static final Object \u6293\u624b(Object object, Method storageVolumeArray, Object[] object2) {
        block12: {
            block13: {
                object = super.\u8d4b\u80fd(object, (Method)storageVolumeArray, (Object[])object2);
                if (!\u6c34\u4f4d.\u8d4b\u80fd) break block12;
                if (!(object instanceof Object[])) break block12;
                storageVolumeArray = (StorageVolume[])object;
                if (storageVolumeArray.length != 0) break block13;
                return object;
            }
            StorageVolume[] storageVolumeArray2 = storageVolumeArray;
            object2 = \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mPath");
            int n = storageVolumeArray2.length;
            for (int i = 0; i < n; ++i) {
                StorageVolume storageVolume;
                try {
                    storageVolume = storageVolumeArray[i];
                }
                catch (Throwable throwable) {}
                if (!Intrinsics.areEqual((Object)storageVolume.getState(), (Object)"mounted")) continue;
                StorageVolume[] storageVolumeArray3 = new StorageVolume[1];
                storageVolumeArray = storageVolumeArray3;
                storageVolumeArray3[0] = storageVolume;
                \u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u4f18\u5148\u7ea7.\u8d4b\u80fd((\u81ea\u6d3d)object2, storageVolume, storageVolumeArray, arg_0));
                return storageVolumeArray3;
                break;
            }
        }
        return object;
    }

    public static void \u8d4b\u80fd(String string) {
        File file;
        Object object;
        try {
            object = \u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(StorageVolume.class);
        }
        catch (Exception exception) {
            return;
        }
        File file2 = file;
        file = new File(string);
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mPath").\u8d4b\u80fd(object, (Object)file2);
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mInternalPath").\u8d4b\u80fd(object, (Object)file2);
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mDescription").\u8d4b\u80fd(object, (Object)"external");
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mId").\u8d4b\u80fd(object, (Object)"0");
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mState").\u8d4b\u80fd(object, (Object)"mounted");
        \u771f\u9999.\u8d4b\u80fd(StorageVolume.class, "mOwner").\u8d4b\u80fd(object, (Object)UserHandle.getUserHandleForUid((int)0));
        \u4e2d\u53f0 = (arg_0, arg_1, arg_2) -> \u4f18\u5148\u7ea7.\u8d4b\u80fd(new StorageVolume[]{object}, arg_0, arg_1, arg_2);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u4e2d\u53f0.invoke(object, (Object)method, (Object)objectArray);
    }
}

