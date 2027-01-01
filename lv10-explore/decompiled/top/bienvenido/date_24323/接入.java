/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.Parcel
 *  android.os.Parcelable
 *  android.os.Parcelable$Creator
 */
package top.bienvenido.date_24323;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.List;

public abstract class \u63a5\u5165 {
    public static Object \u8d4b\u80fd(Parcel parcel, Parcelable.Creator creator) {
        if (parcel.readInt() != 0) {
            return creator.createFromParcel(parcel);
        }
        return null;
    }

    public static void \u8d4b\u80fd(Parcel parcel, Parcelable parcelable, int n) {
        if (parcelable != null) {
            parcel.writeInt(1);
            parcelable.writeToParcel(parcel, n);
            return;
        }
        parcel.writeInt(0);
    }

    public static void \u8d4b\u80fd(Parcel parcel, List list, int n) {
        if (list == null) {
            parcel.writeInt(-1);
            return;
        }
        int n2 = list.size();
        parcel.writeInt(n2);
        for (int i = 0; i < n2; ++i) {
            \u63a5\u5165.\u8d4b\u80fd(parcel, (Parcelable)list.get(i), n);
        }
    }
}

