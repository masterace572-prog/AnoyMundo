/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.pm.PackageInfo
 *  android.content.pm.PackageManager$ComponentEnabledSetting
 *  android.content.pm.ProviderInfo
 *  android.content.pm.ResolveInfo
 *  android.content.pm.ServiceInfo
 *  android.os.Binder
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u6253\u78e8;
import top.bienvenido.date_24323.\u63a5\u5165;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u94f8\u9020;

public abstract class \u6388\u6743
extends Binder
implements \u94f8\u9020 {
    public static final /* synthetic */ int \u8d4b\u80fd;

    public \u6388\u6743() {
        \u6388\u6743 \u6388\u67432 = this;
        \u6388\u67432.attachInterface(this, "MundoPackageManagerService");
    }

    public final IBinder asBinder() {
        return this;
    }

    public final boolean onTransact(int n, Parcel parcel, Parcel parcel2, int n2) {
        String string = "MundoPackageManagerService";
        if (n >= 1 && n <= 0xFFFFFF) {
            parcel.enforceInterface(string);
        }
        if (n == 1598968902) {
            parcel2.writeString(string);
            return true;
        }
        switch (n) {
            default: {
                return super.onTransact(n, parcel, parcel2, n2);
            }
            case 37: {
                int n3 = ((\u8fb9\u754c)this).\u8d4b\u80fd((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR));
                parcel2.writeNoException();
                parcel2.writeInt(n3);
                break;
            }
            case 36: {
                n = parcel.readInt();
                ((\u8fb9\u754c)this).\u8d4b\u80fd((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR), n);
                parcel2.writeNoException();
                break;
            }
            case 35: {
                ((\u8fb9\u754c)this).\u8d4b\u80fd(parcel.createTypedArrayList(PackageManager.ComponentEnabledSetting.CREATOR));
                parcel2.writeNoException();
                break;
            }
            case 34: {
                int n4 = ((\u8fb9\u754c)this).\u843d\u5730(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n4);
                break;
            }
            case 33: {
                ((\u8fb9\u754c)this).\u6293\u624b(parcel.readInt());
                break;
            }
            case 32: {
                ArrayList arrayList = ((\u8fb9\u754c)this).\u6293\u624b();
                parcel2.writeNoException();
                parcel2.writeStringList((List)arrayList);
                break;
            }
            case 31: {
                int n5 = ((\u8fb9\u754c)this).\u6293\u624b(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n5);
                break;
            }
            case 30: {
                \u8fb9\u754c.\u843d\u5730.block(10000L);
                parcel2.writeNoException();
                break;
            }
            case 29: {
                String[] stringArray = ((\u8fb9\u754c)this).\u6c89\u6dc0(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeStringArray(stringArray);
                break;
            }
            case 28: {
                String string2 = parcel.readString();
                ((\u8fb9\u754c)this).\u4e2d\u53f0(parcel.readString(), string2);
                break;
            }
            case 27: {
                String string3 = parcel.readString();
                ((\u8fb9\u754c)this).\u7ed9\u5230(parcel.readString(), string3);
                break;
            }
            case 26: {
                n = parcel.readInt();
                int n6 = ((\u8fb9\u754c)this).\u8d4b\u80fd(parcel.readString(), n);
                parcel2.writeNoException();
                parcel2.writeInt(n6);
                break;
            }
            case 25: {
                int n7 = ((\u8fb9\u754c)this).\u6f0f\u6597(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n7);
                break;
            }
            case 24: {
                String[] stringArray = ((\u8fb9\u754c)this).\u8d4b\u80fd(parcel.createIntArray());
                parcel2.writeNoException();
                parcel2.writeStringArray(stringArray);
                break;
            }
            case 23: {
                String string2 = ((\u8fb9\u754c)this).\u8d4b\u80fd(parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeString(string2);
                break;
            }
            case 22: {
                String[] stringArray = ((\u8fb9\u754c)this).\u6c89\u6dc0(parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeStringArray(stringArray);
                break;
            }
            case 21: {
                int n8 = ((\u8fb9\u754c)this).\u4f18\u5316(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n8);
                break;
            }
            case 20: {
                ((\u8fb9\u754c)this).\u540c\u6b65(parcel.readString());
                break;
            }
            case 19: {
                String string3 = ((\u8fb9\u754c)this).\u8fed\u4ee3(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeString(string3);
                break;
            }
            case 18: {
                String string6 = parcel.readString();
                ArrayList arrayList = ((\u8fb9\u754c)this).\u5e73\u53f0(parcel.readString(), string6);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, arrayList, 1);
                break;
            }
            case 17: {
                ProviderInfo providerInfo = ((\u8fb9\u754c)this).\u7ed9\u5230(parcel.readString());
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)providerInfo, 1);
                break;
            }
            case 16: {
                ArrayList arrayList = ((\u8fb9\u754c)this).\u843d\u5730(parcel.readInt());
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, arrayList, 1);
                break;
            }
            case 15: {
                ArrayList arrayList = ((\u8fb9\u754c)this).\u4e2d\u53f0(parcel.readInt());
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, arrayList, 1);
                break;
            }
            case 14: {
                String string7 = parcel.readString();
                int n9 = parcel.readInt();
                List list = ((\u8fb9\u754c)this).\u6f0f\u6597((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string7, n9);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, list, 1);
                break;
            }
            case 13: {
                String string8 = parcel.readString();
                int n10 = parcel.readInt();
                List list = ((\u8fb9\u754c)this).\u6293\u624b((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string8, n10);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, list, 1);
                break;
            }
            case 12: {
                String string9 = parcel.readString();
                int n11 = parcel.readInt();
                ResolveInfo resolveInfo = (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(((\u8fb9\u754c)this).\u4e2d\u53f0((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string9, n11)));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)resolveInfo, 1);
                break;
            }
            case 11: {
                String string10 = parcel.readString();
                int n12 = parcel.readInt();
                ResolveInfo resolveInfo = (ResolveInfo)CollectionsKt.firstOrNull((List)\u6253\u78e8.\u8d4b\u80fd(((\u8fb9\u754c)this).\u6293\u624b((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string10, n12)));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)resolveInfo, 1);
                break;
            }
            case 10: {
                String string11 = parcel.readString();
                int n13 = parcel.readInt();
                List list = ((\u8fb9\u754c)this).\u8d4b\u80fd((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string11, n13);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, list, 1);
                break;
            }
            case 9: {
                String string12 = parcel.readString();
                int n14 = parcel.readInt();
                List list = ((\u8fb9\u754c)this).\u4e2d\u53f0((Intent)\u63a5\u5165.\u8d4b\u80fd(parcel, Intent.CREATOR), string12, n14);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, list, 1);
                break;
            }
            case 8: {
                ProviderInfo providerInfo = (ProviderInfo)\u8fb9\u754c.\u6f0f\u6597((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)providerInfo, 1);
                break;
            }
            case 7: {
                ServiceInfo serviceInfo = (ServiceInfo)\u8fb9\u754c.\u6f0f\u6597((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)serviceInfo, 1);
                break;
            }
            case 6: {
                ActivityInfo activityInfo = (ActivityInfo)\u8fb9\u754c.\u6f0f\u6597((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)activityInfo, 1);
                break;
            }
            case 5: {
                ActivityInfo activityInfo = (ActivityInfo)\u8fb9\u754c.\u6f0f\u6597((ComponentName)\u63a5\u5165.\u8d4b\u80fd(parcel, ComponentName.CREATOR));
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)activityInfo, 1);
                break;
            }
            case 4: {
                n = parcel.readInt();
                ApplicationInfo applicationInfo = ((\u8fb9\u754c)this).\u6293\u624b(parcel.readString(), n);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)applicationInfo, 1);
                break;
            }
            case 3: {
                n = parcel.readInt();
                PackageInfo packageInfo = ((\u8fb9\u754c)this).\u4e2d\u53f0(parcel.readString(), n);
                parcel2.writeNoException();
                \u63a5\u5165.\u8d4b\u80fd(parcel2, (Parcelable)packageInfo, 1);
                break;
            }
            case 2: {
                int n9 = \u8fb9\u754c.\u4e2d\u53f0.containsKey(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n9);
                break;
            }
            case 1: {
                int n10 = ((\u8fb9\u754c)this).\u5bf9\u6807(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(n10);
            }
        }
        return true;
    }
}

