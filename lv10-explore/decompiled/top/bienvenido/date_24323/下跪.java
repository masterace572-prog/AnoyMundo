/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.IBinder
 *  android.os.Parcel
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.IBinder;
import android.os.Parcel;
import top.bienvenido.date_24323.\u8ba2\u9605;

public final class \u4e0b\u8dea
implements \u8ba2\u9605 {
    public final IBinder \u8d4b\u80fd;

    public \u4e0b\u8dea(IBinder iBinder) {
        this.\u8d4b\u80fd = iBinder;
    }

    public final IBinder asBinder() {
        return this.\u8d4b\u80fd;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u6293\u624b(Uri uri, IBinder iBinder, boolean bl) {
        Parcel parcel;
        Parcel parcel2;
        Parcel parcel3;
        Parcel parcel4 = Parcel.obtain();
        Parcel parcel5 = Parcel.obtain();
        try {
            parcel4.writeInterfaceToken("MundoContentService");
            int n = 0;
            if (uri != null) {
                parcel4.writeInt(1);
                uri.writeToParcel(parcel4, n);
            } else {
                parcel4.writeInt(0);
            }
            parcel3 = parcel4;
            Parcel parcel6 = parcel5;
            parcel2 = parcel6;
            parcel = parcel6;
            parcel4.writeInt(bl ? 1 : 0);
            parcel4.writeStrongBinder(iBinder);
            this.\u8d4b\u80fd.transact(1, parcel4, parcel5, 0);
        }
        catch (Throwable throwable) {
            parcel5.recycle();
            parcel4.recycle();
            throw throwable;
        }
        {
            parcel2.readException();
        }
        parcel.recycle();
        parcel3.recycle();
    }

    @Override
    public final void \u843d\u5730(IBinder iBinder) {
        Parcel parcel = Parcel.obtain();
        Parcel parcel2 = Parcel.obtain();
        try {
            parcel.writeInterfaceToken("MundoContentService");
            parcel.writeStrongBinder(iBinder);
            this.\u8d4b\u80fd.transact(2, parcel, parcel2, 0);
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

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(Uri uri, IBinder iBinder, boolean bl) {
        Parcel parcel;
        Parcel parcel2;
        Parcel parcel3;
        Parcel parcel4 = Parcel.obtain();
        Parcel parcel5 = Parcel.obtain();
        try {
            parcel4.writeInterfaceToken("MundoContentService");
            int n = 0;
            if (uri != null) {
                parcel4.writeInt(1);
                uri.writeToParcel(parcel4, n);
            } else {
                parcel4.writeInt(0);
            }
            parcel3 = parcel4;
            Parcel parcel6 = parcel5;
            parcel2 = parcel6;
            parcel = parcel6;
            parcel4.writeStrongBinder(iBinder);
            parcel4.writeInt(bl ? 1 : 0);
            this.\u8d4b\u80fd.transact(3, parcel4, parcel5, 0);
        }
        catch (Throwable throwable) {
            parcel5.recycle();
            parcel4.recycle();
            throw throwable;
        }
        {
            parcel2.readException();
        }
        parcel.recycle();
        parcel3.recycle();
    }
}

