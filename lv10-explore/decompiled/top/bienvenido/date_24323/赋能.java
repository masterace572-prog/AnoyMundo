/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.Parcel
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.Parcel;
import java.util.Map;
import top.bienvenido.date_24323.\u515c\u5e95;

public final class \u8d4b\u80fd {
    public Account \u8d4b\u80fd;
    public String \u6293\u624b;
    public final \u515c\u5e95 \u4e2d\u53f0;
    public final \u515c\u5e95 \u95ed\u73af;
    public long \u843d\u5730;

    public \u8d4b\u80fd(Account account) {
        \u515c\u5e95 \u515c\u5e952;
        \u515c\u5e95 \u515c\u5e953;
        ((\u8d4b\u80fd)object).\u8d4b\u80fd = account;
        Object object = \u515c\u5e953;
        \u515c\u5e953 = new \u515c\u5e95(0);
        v1.\u4e2d\u53f0 = object;
        object = \u515c\u5e952;
        \u515c\u5e952 = new \u515c\u5e95(0);
        v1.\u95ed\u73af = object;
    }

    public \u8d4b\u80fd(Parcel parcel) {
        Object object = (Account)parcel.readParcelable(Account.class.getClassLoader());
        if (object == null) {
            Account account;
            object = account;
            account = new Account(parcel);
        }
        this((Account)object);
        this.\u6293\u624b = parcel.readString();
        object = (Map)((Object)parcel.readSerializable());
        if (object != null) {
            this.\u4e2d\u53f0.putAll(object);
        }
        if ((object = (Map)((Object)parcel.readSerializable())) != null) {
            this.\u95ed\u73af.putAll(object);
        }
        this.\u843d\u5730 = parcel.readLong();
    }
}

