/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable$Creator
 *  android.os.Process
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6fc0\u6d3b;

public abstract class \u6fc0\u52b1
extends Binder
implements \u6fc0\u6d3b {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u6fc0\u52b1() {
        \u6fc0\u52b1 \u6fc0\u52b12 = this;
        \u6fc0\u52b12.attachInterface(this, "MundoAppThread");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel parcel, Parcel object, int n2) {
        String string = "MundoAppThread";
        if (n >= 1 && n <= 0xFFFFFF) {
            parcel.enforceInterface(string);
        }
        if (n == 1598968902) {
            object.writeString(string);
            return true;
        }
        switch (n) {
            default: {
                return super.onTransact(n, parcel, object, n2);
            }
            case 9: {
                \u6fc0\u52b1 \u6fc0\u52b12 = object2;
                Object object2 = parcel.readString();
                ((\u6bb5\u4f4d)\u6fc0\u52b12).\u54cd\u5e94((String)object2);
                break;
            }
            case 8: {
                IBinder iBinder = parcel.readStrongBinder();
                object = parcel.readString();
                Parcelable.Creator creator = Intent.CREATOR;
                ((\u6bb5\u4f4d)object2).\u8d4b\u80fd((Intent)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null), iBinder, (String)object);
                break;
            }
            case 7: {
                Parcel parcel2 = object;
                \u6fc0\u52b1 \u6fc0\u52b13 = object2;
                Object object2 = parcel.readString();
                object2 = ((\u6bb5\u4f4d)\u6fc0\u52b13).\u5bf9\u9f50((String)object2);
                parcel2.writeNoException();
                parcel2.writeStrongBinder((IBinder)object2);
                break;
            }
            case 6: {
                Process.killProcess((int)Process.myPid());
                break;
            }
            case 5: {
                \u6fc0\u52b1 \u6fc0\u52b14 = object2;
                Object object2 = parcel.readStrongBinder();
                ((\u6bb5\u4f4d)\u6fc0\u52b14).\u6c89\u6dc0((IBinder)object2);
                break;
            }
            case 4: {
                IBinder iBinder = parcel.readStrongBinder();
                object = parcel.readString();
                n2 = parcel.readInt();
                string = Intent.CREATOR;
                parcel = (Intent)(parcel.readInt() != 0 ? string.createFromParcel(parcel) : null);
                ((\u6bb5\u4f4d)object2).\u8d4b\u80fd((String)object, (Intent)parcel, iBinder, n2);
                break;
            }
            case 3: {
                IBinder iBinder = parcel.readStrongBinder();
                object = Intent.CREATOR;
                parcel = (Intent)(parcel.readInt() != 0 ? object.createFromParcel(parcel) : null);
                ((\u6bb5\u4f4d)object2).\u6293\u624b(iBinder, (Intent)parcel);
                break;
            }
            case 2: {
                IBinder iBinder = parcel.readStrongBinder();
                object = Intent.CREATOR;
                parcel = (Intent)(parcel.readInt() != 0 ? object.createFromParcel(parcel) : null);
                ((\u6bb5\u4f4d)object2).\u8d4b\u80fd(iBinder, (Intent)parcel);
                break;
            }
            case 1: {
                String string2 = parcel.readString();
                object = parcel.readString();
                String string3 = parcel.readString();
                boolean bl = parcel.readInt() != 0;
                Object object3 = object2;
                Object object2 = parcel.readString();
                ((\u6bb5\u4f4d)object3).\u8d4b\u80fd(string2, (String)object, string3, bl, (String)object2);
            }
        }
        return true;
    }
}

