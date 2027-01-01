/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable$Creator
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import top.bienvenido.date_24323.\u75d2\u70b9;
import top.bienvenido.date_24323.\u8ba2\u9605;

public abstract class \u81f4\u656c
extends Binder
implements \u8ba2\u9605 {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u81f4\u656c() {
        \u81f4\u656c \u81f4\u656c2 = this;
        \u81f4\u656c2.attachInterface(this, "MundoContentService");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel parcel, Parcel parcel2, int n2) {
        String string = "MundoContentService";
        if (n >= 1 && n <= 0xFFFFFF) {
            parcel.enforceInterface(string);
        }
        if (n == 1598968902) {
            parcel2.writeString(string);
            return true;
        }
        if (n != 1) {
            if (n != 2) {
                if (n != 3) {
                    return super.onTransact(n, parcel, parcel2, n2);
                }
                Parcelable.Creator creator = Uri.CREATOR;
                creator = (Uri)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null);
                Parcel parcel3 = parcel;
                parcel = parcel3.readStrongBinder();
                n2 = parcel3.readInt() != 0 ? 1 : 0;
                ((\u75d2\u70b9)this).\u8d4b\u80fd((Uri)creator, (IBinder)parcel, n2 != 0);
                parcel2.writeNoException();
            } else {
                \u81f4\u656c \u81f4\u656c2 = this;
                this = parcel.readStrongBinder();
                ((\u75d2\u70b9)\u81f4\u656c2).\u843d\u5730((IBinder)this);
                parcel2.writeNoException();
            }
        } else {
            Parcelable.Creator creator = Uri.CREATOR;
            creator = (Uri)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null);
            n2 = parcel.readInt() != 0 ? 1 : 0;
            \u81f4\u656c \u81f4\u656c3 = this;
            this = parcel.readStrongBinder();
            ((\u75d2\u70b9)\u81f4\u656c3).\u6293\u624b((Uri)creator, (IBinder)this, n2 != 0);
            parcel2.writeNoException();
        }
        return true;
    }
}

