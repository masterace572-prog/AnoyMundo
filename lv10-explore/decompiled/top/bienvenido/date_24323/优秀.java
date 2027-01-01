/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityManager$RunningAppProcessInfo
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.IntentFilter
 *  android.content.pm.ProviderInfo
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 */
package top.bienvenido.date_24323;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ProviderInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u6bd4\u5fc3;
import top.bienvenido.date_24323.\u7b14\u82af;

public final class \u4f18\u79c0
implements \u7b14\u82af {
    public final IBinder \u8d4b\u80fd;

    public \u4f18\u79c0(IBinder iBinder) {
        this.\u8d4b\u80fd = iBinder;
    }

    public final IBinder asBinder() {
        return this.\u8d4b\u80fd;
    }

    @Override
    public final IBinder \u8d4b\u80fd(String string, String string2, ProviderInfo[] providerInfoArray, String[] stringArray, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            parcel.writeInt(providerInfoArray.length);
            parcel.writeInt(stringArray.length);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(1, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        IBinder iBinder = parcel2.readStrongBinder();
        Parcel parcel3 = parcel2;
        parcel2.readTypedArray((Object[])providerInfoArray, ProviderInfo.CREATOR);
        parcel3.readStringArray(stringArray);
        parcel3.recycle();
        parcel.recycle();
        return iBinder;
    }

    @Override
    public final ComponentName \u843d\u5730(Intent intent, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        parcel.writeInterfaceToken("MundoActivityManagerService");
        \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
        parcel.writeString(string);
        ((\u4f18\u79c0)object).\u8d4b\u80fd.transact(2, parcel, parcel2, 0);
        try {
            parcel2.readException();
            Object object = ComponentName.CREATOR;
            object = parcel2.readInt() != 0 ? object.createFromParcel(parcel2) : null;
            return (ComponentName)object;
        }
        finally {
            parcel2.recycle();
            parcel.recycle();
        }
    }

    @Override
    public final int \u4e2d\u53f0(Intent intent, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(3, parcel, parcel2, 0);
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
    public final boolean \u8d4b\u80fd(ComponentName componentName, IBinder iBinder, int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
            parcel.writeStrongBinder(iBinder);
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(4, parcel, parcel2, 0);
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
    public final int \u6293\u624b(Intent intent, IBinder iBinder, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeStrongBinder(iBinder);
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(5, parcel, parcel2, 0);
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
    public final boolean \u4e2d\u53f0(IBinder iBinder) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeStrongBinder(iBinder);
            this.\u8d4b\u80fd.transact(6, parcel, parcel2, 0);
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
    public final boolean \u8d4b\u80fd(IBinder iBinder, Intent intent, IBinder iBinder2) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeStrongBinder(iBinder);
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeStrongBinder(iBinder2);
            this.\u8d4b\u80fd.transact(7, parcel, parcel2, 0);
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
    public final IBinder \u8d4b\u80fd(ComponentName componentName, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)componentName, 0);
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(8, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        IBinder iBinder = parcel2.readStrongBinder();
        parcel2.recycle();
        parcel.recycle();
        return iBinder;
    }

    @Override
    public final ArrayList \u6f0f\u6597(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(9, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        ArrayList arrayList = parcel2.createTypedArrayList(ActivityManager.RunningAppProcessInfo.CREATOR);
        parcel2.recycle();
        parcel.recycle();
        return arrayList;
    }

    @Override
    public final String[] \u95ed\u73af(int n) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeInt(n);
            this.\u8d4b\u80fd.transact(10, parcel, parcel2, 0);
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
    public final void \u8d4b\u80fd(int n, IBinder iBinder, IntentFilter intentFilter) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeInt(n);
            parcel.writeStrongBinder(iBinder);
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intentFilter, 0);
            this.\u8d4b\u80fd.transact(11, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final void \u6293\u624b(IBinder iBinder) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeStrongBinder(iBinder);
            this.\u8d4b\u80fd.transact(12, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final int \u6293\u624b(Intent intent, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(13, parcel, parcel2, 0);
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
    public final void \u95ed\u73af(String string, String string2) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            this.\u8d4b\u80fd.transact(14, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final boolean \u6f0f\u6597(String string, String string2) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            this.\u8d4b\u80fd.transact(15, parcel, parcel2, 0);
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
    public final void \u95ed\u73af() {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            this.\u8d4b\u80fd.transact(16, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final IBinder \u95ed\u73af(Intent intent, String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)intent, 0);
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(17, parcel, parcel2, 0);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            parcel.recycle();
            throw throwable;
        }
        parcel2.readException();
        IBinder iBinder = parcel2.readStrongBinder();
        parcel2.recycle();
        parcel.recycle();
        return iBinder;
    }

    @Override
    public final void \u5e73\u53f0(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(18, parcel, parcel2, 0);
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
    public final void \u8d4b\u80fd(String string, String string2, String string3) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoActivityManagerService");
            parcel.writeString(string);
            parcel.writeString(string2);
            parcel.writeString(string3);
            this.\u8d4b\u80fd.transact(19, parcel, parcel2, 0);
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
}

