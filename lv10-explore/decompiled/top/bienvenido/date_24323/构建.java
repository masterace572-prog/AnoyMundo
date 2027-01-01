/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 *  android.os.Parcelable$Creator
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.List;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u642d\u5efa;

public abstract class \u6784\u5efa
extends Binder
implements \u5e03\u5c40 {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u6784\u5efa() {
        \u6784\u5efa \u6784\u5efa2 = this;
        \u6784\u5efa2.attachInterface(this, "MundoWindowManagerService");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel parcel, Parcel parcel2, int n2) {
        String string = "MundoWindowManagerService";
        if (n >= 1 && n <= 0xFFFFFF) {
            parcel.enforceInterface(string);
        }
        if (n == 1598968902) {
            parcel2.writeString(string);
            return true;
        }
        switch (n) {
            default: {
                Object object2;
                return super.onTransact(n, parcel, parcel2, n2);
            }
            case 20: {
                parcel.readString();
                break;
            }
            case 19: {
                Object object2;
                int n3 = ((\u516c\u5173)object2).\u4e2d\u53f0();
                parcel2.writeNoException();
                parcel2.writeInt(n3);
                break;
            }
            case 18: {
                Object object2;
                String string2 = ((\u516c\u5173)object2).\u8d4b\u80fd();
                parcel2.writeNoException();
                parcel2.writeString(string2);
                break;
            }
            case 17: {
                Object object2;
                \u6784\u5efa \u6784\u5efa2 = object2;
                object2 = parcel.readString();
                ((\u516c\u5173)\u6784\u5efa2).\u4e2d\u53f0((String)object2);
                break;
            }
            case 16: {
                Object object2;
                \u6784\u5efa \u6784\u5efa3 = object2;
                object2 = parcel.readStrongBinder();
                int n4 = ((\u516c\u5173)\u6784\u5efa3).\u95ed\u73af((IBinder)object2);
                parcel2.writeNoException();
                parcel2.writeInt(n4);
                break;
            }
            case 15: {
                Object object2;
                \u6784\u5efa \u6784\u5efa4 = object2;
                object2 = parcel.readString();
                String string3 = parcel.readString();
                ((\u516c\u5173)\u6784\u5efa4).\u843d\u5730((String)object2, string3);
                break;
            }
            case 14: {
                Object object2;
                \u6784\u5efa \u6784\u5efa5 = object2;
                object2 = parcel.readString();
                String string4 = parcel.readString();
                int n5 = ((\u516c\u5173)\u6784\u5efa5).\u6293\u624b((String)object2, string4);
                parcel2.writeNoException();
                parcel2.writeInt(n5);
                break;
            }
            case 13: {
                Object object2;
                \u6784\u5efa \u6784\u5efa6 = object2;
                object2 = parcel.readStrongBinder();
                String string3 = ((\u516c\u5173)\u6784\u5efa6).\u7ed9\u5230((IBinder)object2);
                parcel2.writeNoException();
                parcel2.writeString(string3);
                break;
            }
            case 12: {
                Object object2;
                \u6784\u5efa \u6784\u5efa7 = object2;
                object2 = parcel.readStrongBinder();
                ComponentName componentName = ((\u516c\u5173)\u6784\u5efa7).\u8d4b\u80fd((IBinder)object2);
                parcel2.writeNoException();
                \u642d\u5efa.\u8d4b\u80fd(parcel2, (Parcelable)componentName, 1);
                break;
            }
            case 11: {
                Object object2;
                \u6784\u5efa \u6784\u5efa8 = object2;
                object2 = parcel.readStrongBinder();
                String string6 = parcel.readString();
                String string7 = parcel.readString();
                string = parcel.readString();
                int n6 = parcel.readInt();
                ((\u516c\u5173)\u6784\u5efa8).\u8d4b\u80fd((IBinder)object2, string6, string7, string, n6);
                parcel2.writeNoException();
                break;
            }
            case 10: {
                Object object2;
                long l = parcel.readLong();
                int n7 = parcel.readInt();
                List list = ((\u516c\u5173)object2).\u8d4b\u80fd(l, n7);
                parcel2.writeNoException();
                n = 1;
                if (list == null) {
                    parcel2.writeInt(-1);
                    break;
                }
                n7 = list.size();
                parcel2.writeInt(n7);
                for (n2 = 0; n2 < n7; ++n2) {
                    \u642d\u5efa.\u8d4b\u80fd(parcel2, (Parcelable)list.get(n2), n);
                }
                break;
            }
            case 9: {
                Object object2;
                long l = parcel.readLong();
                List list = ((\u516c\u5173)object2).\u8d4b\u80fd(l);
                parcel2.writeNoException();
                n = 1;
                if (list == null) {
                    parcel2.writeInt(-1);
                    break;
                }
                int n8 = list.size();
                parcel2.writeInt(n8);
                for (n2 = 0; n2 < n8; ++n2) {
                    \u642d\u5efa.\u8d4b\u80fd(parcel2, (Parcelable)list.get(n2), n);
                }
                break;
            }
            case 8: {
                Object object2;
                \u6784\u5efa \u6784\u5efa9 = object2;
                object2 = parcel.readStrongBinder();
                ((\u516c\u5173)\u6784\u5efa9).\u6f0f\u6597((IBinder)object2);
                break;
            }
            case 7: {
                Object object2 = parcel.readString();
                \u516c\u5173.\u8d4b\u80fd(null, parcel.readString(), (String)object2);
                break;
            }
            case 6: {
                Object object2;
                \u6784\u5efa \u6784\u5efa10 = object2;
                object2 = parcel.readString();
                String string8 = parcel.readString();
                int n6 = ((\u516c\u5173)\u6784\u5efa10).\u6f0f\u6597((String)object2, string8);
                parcel2.writeNoException();
                parcel2.writeInt(n6);
                break;
            }
            case 5: {
                Object object2;
                \u6784\u5efa \u6784\u5efa11 = object2;
                object2 = parcel.readStrongBinder();
                IBinder iBinder = parcel.readStrongBinder();
                ((\u516c\u5173)\u6784\u5efa11).\u8d4b\u80fd((IBinder)object2, iBinder);
                break;
            }
            case 4: {
                Object object2;
                long l = parcel.readLong();
                Parcelable.Creator creator = Intent.CREATOR;
                creator = (Intent)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null);
                Intent intent = ((\u516c\u5173)object2).\u8d4b\u80fd(l, (Intent)creator);
                parcel2.writeNoException();
                \u642d\u5efa.\u8d4b\u80fd(parcel2, (Parcelable)intent, 1);
                break;
            }
            case 3: {
                Object object2;
                Parcelable.Creator creator = Intent.CREATOR;
                Object object = object2;
                object2 = parcel.readString();
                ((\u516c\u5173)object).\u8d4b\u80fd((Intent)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null), (String)object2);
                break;
            }
            case 2: {
                Object object2;
                \u6784\u5efa \u6784\u5efa12 = object2;
                object2 = parcel.readStrongBinder();
                Intent[] intentArray = (Intent[])parcel.createTypedArray(Intent.CREATOR);
                int n10 = parcel.readInt();
                Intent[] intentArray2 = ((\u516c\u5173)\u6784\u5efa12).\u8d4b\u80fd((IBinder)object2, intentArray, n10);
                parcel2.writeNoException();
                parcel2.writeTypedArray((Parcelable[])intentArray2, 1);
                break;
            }
            case 1: {
                Object object2;
                IBinder iBinder = parcel.readStrongBinder();
                Parcelable.Creator creator = Intent.CREATOR;
                creator = (Intent)(parcel.readInt() != 0 ? creator.createFromParcel(parcel) : null);
                int n11 = parcel.readInt();
                boolean bl = parcel.readInt() != 0;
                Intent intent = ((\u516c\u5173)object2).\u8d4b\u80fd(iBinder, (Intent)creator, n11, bl);
                parcel2.writeNoException();
                \u642d\u5efa.\u8d4b\u80fd(parcel2, (Parcelable)intent, 1);
            }
        }
        return true;
    }
}

