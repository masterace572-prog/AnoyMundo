/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.AuthenticatorDescription
 *  android.os.Binder
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 *  android.os.Parcelable$Creator
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.AuthenticatorDescription;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.HashMap;
import java.util.Map;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u88c2\u53d8;

public abstract class \u66dd\u5149
extends Binder
implements \u589e\u957f {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u66dd\u5149() {
        \u66dd\u5149 \u66dd\u51492 = this;
        \u66dd\u51492.attachInterface(this, "MundoAccountManagerService");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel bundle, Parcel parcel, int n2) {
        String string = "MundoAccountManagerService";
        if (n >= 1 && n <= 0xFFFFFF) {
            bundle.enforceInterface(string);
        }
        if (n == 1598968902) {
            parcel.writeString(string);
            return true;
        }
        switch (n) {
            default: {
                return super.onTransact(n, (Parcel)bundle, parcel, n2);
            }
            case 26: {
                String string2 = bundle.readString();
                HashMap hashMap = ((\u683c\u5c40)this).\u54cd\u5e94(bundle.readString(), string2);
                parcel.writeNoException();
                parcel.writeMap((Map)hashMap);
                break;
            }
            case 25: {
                Account account = (Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR);
                String string3 = bundle.readString();
                string = Bundle.CREATOR;
                string = (Bundle)(bundle.readInt() != 0 ? string.createFromParcel((Parcel)bundle) : null);
                bundle = bundle.readHashMap(this.getClass().getClassLoader());
                int n3 = ((\u683c\u5c40)this).\u8d4b\u80fd(account, string3, (Bundle)string, (Map)bundle);
                parcel.writeNoException();
                parcel.writeInt(n3);
                break;
            }
            case 24: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                bundle = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)bundle);
                parcel.writeNoException();
                break;
            }
            case 23: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                bundle = bundle.readString();
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, (String)bundle);
                parcel.writeNoException();
                break;
            }
            case 22: {
                IBinder iBinder = bundle.readStrongBinder();
                String string4 = bundle.readString();
                bundle = bundle.readString();
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, string4, (String)bundle);
                parcel.writeNoException();
                break;
            }
            case 21: {
                int n4 = ((\u683c\u5c40)this).\u6293\u624b((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR));
                parcel.writeNoException();
                parcel.writeInt(n4);
                break;
            }
            case 20: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                string = Bundle.CREATOR;
                string = (Bundle)(bundle.readInt() != 0 ? string.createFromParcel((Parcel)bundle) : null);
                boolean bl = bundle.readInt() != 0;
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, (Bundle)string, bl);
                parcel.writeNoException();
                break;
            }
            case 19: {
                IBinder iBinder = bundle.readStrongBinder();
                String string5 = bundle.readString();
                boolean bl = bundle.readInt() != 0;
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, string5, bl);
                parcel.writeNoException();
                break;
            }
            case 18: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                string = bundle.readString();
                boolean bl = bundle.readInt() != 0;
                Parcelable.Creator creator2 = Bundle.CREATOR;
                bundle = (Bundle)(bundle.readInt() != 0 ? creator2.createFromParcel((Parcel)bundle) : null);
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, string, bl, bundle);
                parcel.writeNoException();
                break;
            }
            case 17: {
                IBinder iBinder = bundle.readStrongBinder();
                String string6 = bundle.readString();
                string = bundle.readString();
                String[] stringArray = bundle.createStringArray();
                boolean bl = bundle.readInt() != 0;
                Parcelable.Creator creator = Bundle.CREATOR;
                bundle = (Bundle)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, string6, string, stringArray, bl, bundle);
                parcel.writeNoException();
                break;
            }
            case 16: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                string = bundle.readString();
                boolean bl = bundle.readInt() != 0;
                boolean bl2 = bundle.readInt() != 0;
                Parcelable.Creator creator3 = Bundle.CREATOR;
                bundle = (Bundle)(bundle.readInt() != 0 ? creator3.createFromParcel((Parcel)bundle) : null);
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, string, bl, bl2, bundle);
                parcel.writeNoException();
                break;
            }
            case 15: {
                Account account = (Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR);
                String string7 = bundle.readString();
                bundle = bundle.readString();
                ((\u683c\u5c40)this).\u8d4b\u80fd(account, string7, (String)bundle);
                parcel.writeNoException();
                break;
            }
            case 14: {
                String string8 = bundle.readString();
                ((\u683c\u5c40)this).\u8d4b\u80fd((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR), string8);
                parcel.writeNoException();
                break;
            }
            case 13: {
                Account account = (Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR);
                String string9 = bundle.readString();
                bundle = bundle.readString();
                ((\u683c\u5c40)this).\u6293\u624b(account, string9, (String)bundle);
                parcel.writeNoException();
                break;
            }
            case 12: {
                String string10 = bundle.readString();
                String string2 = ((\u683c\u5c40)this).\u6293\u624b((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR), string10);
                parcel.writeNoException();
                parcel.writeString(string2);
                break;
            }
            case 11: {
                String string12 = bundle.readString();
                ((\u683c\u5c40)this).\u8d4b\u80fd(bundle.readString(), string12);
                parcel.writeNoException();
                break;
            }
            case 10: {
                int n5 = ((\u683c\u5c40)this).\u8d4b\u80fd((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR));
                parcel.writeNoException();
                parcel.writeInt(n5);
                break;
            }
            case 9: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                boolean bl = bundle.readInt() != 0;
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, bl);
                parcel.writeNoException();
                break;
            }
            case 8: {
                IBinder iBinder = bundle.readStrongBinder();
                String string13 = bundle.readString();
                bundle = bundle.createStringArray();
                ((\u683c\u5c40)this).\u6293\u624b(iBinder, string13, (String[])bundle);
                parcel.writeNoException();
                break;
            }
            case 7: {
                IBinder iBinder = bundle.readStrongBinder();
                String string14 = bundle.readString();
                bundle = bundle.createStringArray();
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, string14, (String[])bundle);
                parcel.writeNoException();
                break;
            }
            case 6: {
                IBinder iBinder = bundle.readStrongBinder();
                Parcelable.Creator creator = Account.CREATOR;
                creator = (Account)(bundle.readInt() != 0 ? creator.createFromParcel((Parcel)bundle) : null);
                bundle = bundle.createStringArray();
                ((\u683c\u5c40)this).\u8d4b\u80fd(iBinder, (Account)creator, (String[])bundle);
                parcel.writeNoException();
                break;
            }
            case 5: {
                Account[] accountArray = ((\u683c\u5c40)this).\u8ddf\u8fdb(bundle.readString());
                parcel.writeNoException();
                parcel.writeTypedArray((Parcelable[])accountArray, 1);
                break;
            }
            case 4: {
                bundle.readString();
                bundle.readInt();
                Account[] accountArray = ((\u683c\u5c40)this).\u7ed9\u5230();
                parcel.writeNoException();
                parcel.writeTypedArray((Parcelable[])accountArray, 1);
                break;
            }
            case 3: {
                AuthenticatorDescription[] authenticatorDescriptionArray = ((\u683c\u5c40)this).\u843d\u5730();
                parcel.writeNoException();
                parcel.writeTypedArray((Parcelable[])authenticatorDescriptionArray, 1);
                break;
            }
            case 2: {
                String string15 = bundle.readString();
                String string3 = ((\u683c\u5c40)this).\u4e2d\u53f0((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR), string15);
                parcel.writeNoException();
                parcel.writeString(string3);
                break;
            }
            case 1: {
                String string4 = ((\u683c\u5c40)this).\u4e2d\u53f0((Account)\u88c2\u53d8.\u8d4b\u80fd((Parcel)bundle, Account.CREATOR));
                parcel.writeNoException();
                parcel.writeString(string4);
            }
        }
        return true;
    }
}

