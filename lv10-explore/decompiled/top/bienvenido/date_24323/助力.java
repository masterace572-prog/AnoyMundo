/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.IBinder
 *  android.os.Parcel
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.IBinder;
import android.os.Parcel;
import top.bienvenido.date_24323.\u6fc0\u6d3b;

public final class \u52a9\u529b
implements \u6fc0\u6d3b {
    public final IBinder \u8d4b\u80fd;

    public \u52a9\u529b(IBinder iBinder) {
        this.\u8d4b\u80fd = iBinder;
    }

    public final IBinder asBinder() {
        return this.\u8d4b\u80fd;
    }

    @Override
    public final void \u8d4b\u80fd(String string, String string2, String string3, boolean bl, String string4) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoAppThread");
            parcel.writeString(string);
            parcel.writeString(string2);
            parcel.writeString(string3);
            parcel.writeInt(bl ? 1 : 0);
            parcel.writeString(string4);
            this.\u8d4b\u80fd.transact(1, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, Intent intent) {
        Parcel parcel;
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel2.writeInterfaceToken("MundoAppThread");
            parcel2.writeStrongBinder(iBinder);
            int n = 0;
            if (intent != null) {
                parcel2.writeInt(1);
                intent.writeToParcel(parcel2, n);
            } else {
                parcel2.writeInt(0);
            }
            parcel = parcel2;
            this.\u8d4b\u80fd.transact(2, parcel2, null, 1);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u6293\u624b(IBinder iBinder, Intent intent) {
        Parcel parcel;
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel2.writeInterfaceToken("MundoAppThread");
            parcel2.writeStrongBinder(iBinder);
            int n = 0;
            if (intent != null) {
                parcel2.writeInt(1);
                intent.writeToParcel(parcel2, n);
            } else {
                parcel2.writeInt(0);
            }
            parcel = parcel2;
            this.\u8d4b\u80fd.transact(3, parcel2, null, 1);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(String string, Intent intent, IBinder iBinder, int n) {
        Parcel parcel;
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel2.writeInterfaceToken("MundoAppThread");
            parcel2.writeStrongBinder(iBinder);
            parcel2.writeString(string);
            parcel2.writeInt(n);
            int n2 = 0;
            if (intent != null) {
                parcel2.writeInt(1);
                intent.writeToParcel(parcel2, n2);
            } else {
                parcel2.writeInt(0);
            }
            parcel = parcel2;
            this.\u8d4b\u80fd.transact(4, parcel2, null, 1);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final void \u6c89\u6dc0(IBinder iBinder) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoAppThread");
            parcel.writeStrongBinder(iBinder);
            this.\u8d4b\u80fd.transact(5, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final void \u6f0f\u6597() {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoAppThread");
            this.\u8d4b\u80fd.transact(6, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final IBinder \u5bf9\u9f50(String string) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoAppThread");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(7, parcel, parcel2, 0);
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

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(Intent intent, IBinder iBinder, String string) {
        Parcel parcel;
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel2.writeInterfaceToken("MundoAppThread");
            parcel2.writeStrongBinder(iBinder);
            parcel2.writeString(string);
            int n = 0;
            if (intent != null) {
                parcel2.writeInt(1);
                intent.writeToParcel(parcel2, n);
            } else {
                parcel2.writeInt(0);
            }
            parcel = parcel2;
            this.\u8d4b\u80fd.transact(8, parcel2, null, 1);
        }
        catch (Throwable throwable) {
            parcel2.recycle();
            throw throwable;
        }
        parcel.recycle();
    }

    @Override
    public final void \u54cd\u5e94(String string) {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoAppThread");
            parcel.writeString(string);
            this.\u8d4b\u80fd.transact(9, parcel, null, 1);
        }
        catch (Throwable throwable) {
            parcel.recycle();
            throw throwable;
        }
        parcel.recycle();
    }
}

