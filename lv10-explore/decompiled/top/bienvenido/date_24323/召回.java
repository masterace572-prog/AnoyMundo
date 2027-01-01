/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.PackageInfo
 *  android.content.pm.ProviderInfo
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;
import top.bienvenido.date_24323.\u63a5\u5165;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u53ec\u56de
implements \u94f8\u9020 {
    public final IBinder \u8d4b\u80fd;

    public \u53ec\u56de(IBinder iBinder) {
        this.\u8d4b\u80fd = iBinder;
    }

    public final IBinder asBinder() {
        return this.\u8d4b\u80fd;
    }

    @Override
    public final boolean \u5bf9\u6807(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(1, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        boolean bl = parcel2.readInt() != 0;
        parcel2.recycle();
        parcel.recycle();
        return bl;
    }

    @Override
    public final boolean \u95ed\u73af(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(2, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        boolean bl = parcel2.readInt() != 0;
        parcel2.recycle();
        parcel.recycle();
        return bl;
    }

    @Override
    public final PackageInfo \u4e2d\u53f0(String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        parcel.writeString(string);
        parcel.writeInt(n);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(3, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = PackageInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (PackageInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ApplicationInfo \u6293\u624b(String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        parcel.writeString(string);
        parcel.writeInt(n);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(4, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ApplicationInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ApplicationInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ActivityInfo \u6293\u624b(ComponentName componentName) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(5, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ActivityInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ActivityInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ActivityInfo \u95ed\u73af(ComponentName componentName) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(6, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ActivityInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ActivityInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ServiceInfo \u843d\u5730(ComponentName componentName) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(7, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ServiceInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ServiceInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ProviderInfo \u4e2d\u53f0(ComponentName componentName) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(8, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ProviderInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ProviderInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final List \u4e2d\u53f0(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(9, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ResolveInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final List \u8d4b\u80fd(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(10, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ResolveInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final ResolveInfo \u95ed\u73af(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
        parcel.writeString(string);
        parcel.writeInt(n);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(11, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ResolveInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ResolveInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final ResolveInfo \u843d\u5730(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
        parcel.writeString(string);
        parcel.writeInt(n);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(12, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ResolveInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ResolveInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final List \u6293\u624b(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(13, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ResolveInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final List \u6f0f\u6597(Intent intent, String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(14, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ResolveInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final ProviderInfo \u7ed9\u5230(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoPackageManagerService");
        parcel.writeString(string);
        ((\u53ec\u56de)object).\u8d4b\u80fd.transact(17, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ProviderInfo.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ProviderInfo)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final String \u8fed\u4ee3(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(19, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        String string2 = parcel2.readString();
        parcel2.recycle();
        parcel.recycle();
        return string2;
    }

    @Override
    public final void \u540c\u6b65(String string) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(20, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final int \u4f18\u5316(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(21, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        int n = parcel2.readInt();
        parcel2.recycle();
        parcel.recycle();
        return n;
    }

    @Override
    public final String[] \u6c89\u6dc0(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(22, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        String[] stringArray = parcel2.createStringArray();
        parcel2.recycle();
        parcel.recycle();
        return stringArray;
    }

    @Override
    public final String \u8d4b\u80fd(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(23, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        String string = parcel2.readString();
        parcel2.recycle();
        parcel.recycle();
        return string;
    }

    @Override
    public final String[] \u8d4b\u80fd(int[] nArray) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeIntArray(nArray);
            this.\u8d4b\u80fd.transact(24, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        String[] stringArray = parcel2.createStringArray();
        parcel2.recycle();
        parcel.recycle();
        return stringArray;
    }

    @Override
    public final int \u6f0f\u6597(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(25, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        int n = parcel2.readInt();
        parcel2.recycle();
        parcel.recycle();
        return n;
    }

    @Override
    public final int \u8d4b\u80fd(String string, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(26, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        int n2 = parcel2.readInt();
        parcel2.recycle();
        parcel.recycle();
        return n2;
    }

    @Override
    public final void \u7ed9\u5230(String string, String string2) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            this.\u8d4b\u80fd.transact(27, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final void \u4e2d\u53f0(String string, String string2) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            this.\u8d4b\u80fd.transact(28, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final String[] \u6c89\u6dc0(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(29, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        String[] stringArray = parcel2.createStringArray();
        parcel2.recycle();
        parcel.recycle();
        return stringArray;
    }

    @Override
    public final void \u6c89\u6dc0() {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            this.\u8d4b\u80fd.transact(30, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        parcel2.recycle();
        parcel.recycle();
    }

    @Override
    public final boolean \u6293\u624b(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(31, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        boolean bl = parcel2.readInt() != 0;
        parcel2.recycle();
        parcel.recycle();
        return bl;
    }

    @Override
    public final void \u6293\u624b(int n) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(33, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final boolean \u843d\u5730(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(34, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        boolean bl = parcel2.readInt() != 0;
        parcel2.recycle();
        parcel.recycle();
        return bl;
    }

    @Override
    public final void \u8d4b\u80fd(List list) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, list, 0);
            this.\u8d4b\u80fd.transact(35, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        parcel2.recycle();
        parcel.recycle();
    }

    @Override
    public final void \u8d4b\u80fd(ComponentName componentName, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(36, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        parcel2.recycle();
        parcel.recycle();
    }

    @Override
    public final int \u8d4b\u80fd(ComponentName componentName) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
            this.\u8d4b\u80fd.transact(37, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        int n = parcel2.readInt();
        parcel2.recycle();
        parcel.recycle();
        return n;
    }

    @Override
    public final ArrayList \u4e2d\u53f0(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(15, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(PackageInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final ArrayList \u843d\u5730(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(16, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ApplicationInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final ArrayList \u5e73\u53f0(String string, String string2) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            this.\u8d4b\u80fd.transact(18, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ProviderInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final ArrayList \u6293\u624b() {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoPackageManagerService");
            this.\u8d4b\u80fd.transact(32, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createStringArrayList();
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }
}

