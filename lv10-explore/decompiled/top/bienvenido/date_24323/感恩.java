/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.IntentFilter
 *  android.content.pm.ProviderInfo
 *  android.os.BadParcelableException
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 *  android.os.Parcelable$Creator
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ProviderInfo;
import android.os.BadParcelableException;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u6bd4\u5fc3;
import top.bienvenido.date_24323.\u7b14\u82af;
import top.bienvenido.date_24323.\u9ad8\u5730;

public abstract class \u611f\u6069
extends Binder
implements \u7b14\u82af {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u611f\u6069() {
        \u611f\u6069 \u611f\u60692 = this;
        \u611f\u60692.attachInterface(this, "MundoActivityManagerService");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel object, Parcel parcel, int n2) {
        int n3;
        block24: {
            int n4;
            block25: {
                String string = "MundoActivityManagerService";
                if (n >= 1 && n <= 0xFFFFFF) {
                    object.enforceInterface(string);
                }
                if (n == 1598968902) {
                    parcel.writeString(string);
                    return true;
                }
                switch (n) {
                    default: {
                        Object object2;
                        return super.onTransact(n, (Parcel)object, parcel, n2);
                    }
                    case 19: {
                        Object object2;
                        \u611f\u6069 \u611f\u60692 = object2;
                        object2 = object.readString();
                        String string2 = object.readString();
                        object = object.readString();
                        ((\u5408\u529b)\u611f\u60692).\u8d4b\u80fd((String)object2, string2, (String)object);
                        parcel.writeNoException();
                        break;
                    }
                    case 18: {
                        Object object2;
                        \u611f\u6069 \u611f\u60693 = object2;
                        object2 = object.readString();
                        ((\u5408\u529b)\u611f\u60693).\u5e73\u53f0((String)object2);
                        parcel.writeNoException();
                        break;
                    }
                    case 17: {
                        Object object2;
                        \u611f\u6069 \u611f\u60694 = object2;
                        object2 = (Intent)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, Intent.CREATOR);
                        String string3 = object.readString();
                        IBinder iBinder = ((\u5408\u529b)\u611f\u60694).\u95ed\u73af((Intent)object2, string3);
                        parcel.writeNoException();
                        parcel.writeStrongBinder(iBinder);
                        break;
                    }
                    case 16: {
                        \u9ad8\u5730.\u8d4b\u80fd();
                        break;
                    }
                    case 15: {
                        Object object2 = object.readString();
                        int n5 = \u516c\u5173.\u6293\u624b.\u6f0f\u6597(object.readString(), (String)object2);
                        parcel.writeNoException();
                        parcel.writeInt(n5);
                        break;
                    }
                    case 14: {
                        Object object2;
                        \u611f\u6069 \u611f\u60695 = object2;
                        object2 = object.readString();
                        String string4 = object.readString();
                        ((\u5408\u529b)\u611f\u60695).\u95ed\u73af((String)object2, string4);
                        break;
                    }
                    case 13: {
                        Object object2;
                        \u611f\u6069 \u611f\u60696 = object2;
                        object2 = (Intent)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, Intent.CREATOR);
                        String string5 = object.readString();
                        int n6 = ((\u5408\u529b)\u611f\u60696).\u6293\u624b((Intent)object2, string5);
                        parcel.writeNoException();
                        parcel.writeInt(n6);
                        break;
                    }
                    case 12: {
                        Object object2;
                        \u611f\u6069 \u611f\u60697 = object2;
                        object2 = object.readStrongBinder();
                        ((\u5408\u529b)\u611f\u60697).\u6293\u624b((IBinder)object2);
                        break;
                    }
                    case 11: {
                        Object object2;
                        n = object.readInt();
                        parcel = object.readStrongBinder();
                        Parcelable.Creator creator = IntentFilter.CREATOR;
                        object = (IntentFilter)(object.readInt() != 0 ? creator.createFromParcel((Parcel)object) : null);
                        ((\u5408\u529b)object2).\u8d4b\u80fd(n, (IBinder)parcel, (IntentFilter)object);
                        break;
                    }
                    case 10: {
                        Object object2;
                        int n7 = object.readInt();
                        String[] stringArray = ((\u5408\u529b)object2).\u95ed\u73af(n7);
                        parcel.writeNoException();
                        parcel.writeStringArray(stringArray);
                        break;
                    }
                    case 9: {
                        Object object2;
                        int n8 = object.readInt();
                        ArrayList arrayList = ((\u5408\u529b)object2).\u6f0f\u6597(n8);
                        parcel.writeNoException();
                        n = 1;
                        int n9 = arrayList.size();
                        parcel.writeInt(n9);
                        for (n2 = 0; n2 < n9; ++n2) {
                            \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)arrayList.get(n2), n);
                        }
                        break;
                    }
                    case 8: {
                        Object object2;
                        \u611f\u6069 \u611f\u60698 = object2;
                        object2 = (ComponentName)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, ComponentName.CREATOR);
                        String string6 = object.readString();
                        IBinder iBinder = ((\u5408\u529b)\u611f\u60698).\u8d4b\u80fd((ComponentName)object2, string6);
                        parcel.writeNoException();
                        parcel.writeStrongBinder(iBinder);
                        break;
                    }
                    case 7: {
                        Object object2;
                        IBinder iBinder = object.readStrongBinder();
                        Parcelable.Creator creator = Intent.CREATOR;
                        creator = (Intent)(object.readInt() != 0 ? creator.createFromParcel((Parcel)object) : null);
                        Object object3 = object2;
                        object2 = object.readStrongBinder();
                        int n7 = ((\u5408\u529b)object3).\u8d4b\u80fd(iBinder, (Intent)creator, (IBinder)object2);
                        parcel.writeNoException();
                        parcel.writeInt(n7);
                        break;
                    }
                    case 6: {
                        Object object2;
                        \u611f\u6069 \u611f\u60699 = object2;
                        object2 = object.readStrongBinder();
                        int n8 = ((\u5408\u529b)\u611f\u60699).\u4e2d\u53f0((IBinder)object2);
                        parcel.writeNoException();
                        parcel.writeInt(n8);
                        break;
                    }
                    case 5: {
                        Object object2;
                        \u611f\u6069 \u611f\u606910 = object2;
                        object2 = (Intent)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, Intent.CREATOR);
                        IBinder iBinder = object.readStrongBinder();
                        object = object.readString();
                        int n9 = ((\u5408\u529b)\u611f\u606910).\u6293\u624b((Intent)object2, iBinder, (String)object);
                        parcel.writeNoException();
                        parcel.writeInt(n9);
                        break;
                    }
                    case 4: {
                        Object object2;
                        \u611f\u6069 \u611f\u606911 = object2;
                        object2 = (ComponentName)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, ComponentName.CREATOR);
                        IBinder iBinder = object.readStrongBinder();
                        int n13 = object.readInt();
                        int n10 = ((\u5408\u529b)\u611f\u606911).\u8d4b\u80fd((ComponentName)object2, iBinder, n13);
                        parcel.writeNoException();
                        parcel.writeInt(n10);
                        break;
                    }
                    case 3: {
                        Object object2;
                        \u611f\u6069 \u611f\u606912 = object2;
                        object2 = (Intent)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, Intent.CREATOR);
                        String string7 = object.readString();
                        int n11 = ((\u5408\u529b)\u611f\u606912).\u4e2d\u53f0((Intent)object2, string7);
                        parcel.writeNoException();
                        parcel.writeInt(n11);
                        break;
                    }
                    case 2: {
                        Object object2;
                        \u611f\u6069 \u611f\u606913 = object2;
                        object2 = (Intent)\u6bd4\u5fc3.\u8d4b\u80fd((Parcel)object, Intent.CREATOR);
                        String string8 = object.readString();
                        ComponentName componentName = ((\u5408\u529b)\u611f\u606913).\u843d\u5730((Intent)object2, string8);
                        parcel.writeNoException();
                        \u6bd4\u5fc3.\u8d4b\u80fd(parcel, (Parcelable)componentName, 1);
                        break;
                    }
                    case 1: {
                        Object object2;
                        String string9 = object.readString();
                        String string10 = object.readString();
                        n3 = object.readInt();
                        if (n3 > 1000000) break block24;
                        ProviderInfo[] providerInfoArray = n3 < 0 ? null : new ProviderInfo[n3];
                        n4 = object.readInt();
                        if (n4 > 1000000) break block25;
                        String[] stringArray = n4 < 0 ? null : new String[n4];
                        int n16 = object.readInt();
                        IBinder iBinder = ((\u5408\u529b)object2).\u8d4b\u80fd(string9, string10, providerInfoArray, stringArray, n16);
                        parcel.writeNoException();
                        parcel.writeStrongBinder(iBinder);
                        parcel.writeTypedArray((Parcelable[])providerInfoArray, 1);
                        parcel.writeStringArray(stringArray);
                    }
                }
                return true;
            }
            throw new BadParcelableException("Array too large: " + n4);
        }
        throw new BadParcelableException("Array too large: " + n3);
    }
}

