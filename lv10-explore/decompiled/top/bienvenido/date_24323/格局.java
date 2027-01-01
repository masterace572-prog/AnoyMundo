/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.AuthenticatorDescription
 *  android.accounts.IAccountManagerResponse
 *  android.accounts.IAccountManagerResponse$Stub
 *  android.content.Intent
 *  android.content.pm.ResolveInfo
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Parcel
 *  android.os.Parcelable
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.collections.CollectionsKt
 *  kotlin.collections.IntIterator
 *  kotlin.collections.MapsKt
 *  kotlin.io.FilesKt
 *  kotlin.jvm.internal.Intrinsics
 *  kotlin.ranges.RangesKt
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.AuthenticatorDescription;
import android.accounts.IAccountManagerResponse;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import top.bienvenido.date_24323.\u4e32\u8054;
import top.bienvenido.date_24323.\u4fc3\u6d3b;
import top.bienvenido.date_24323.\u515c\u5e95;
import top.bienvenido.date_24323.\u5165\u53e3;
import top.bienvenido.date_24323.\u523a\u6fc0;
import top.bienvenido.date_24323.\u5408\u529b;
import top.bienvenido.date_24323.\u573a\u666f;
import top.bienvenido.date_24323.\u6253\u6cd5;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u66dd\u5149;
import top.bienvenido.date_24323.\u6709\u98ce\u9669;
import top.bienvenido.date_24323.\u6e20\u9053;
import top.bienvenido.date_24323.\u73a9\u6cd5;
import top.bienvenido.date_24323.\u7ebd\u5e26;
import top.bienvenido.date_24323.\u7ef4\u5ea6;
import top.bienvenido.date_24323.\u89c4\u6a21;
import top.bienvenido.date_24323.\u8d4b\u80fd;
import top.bienvenido.date_24323.\u8fc7\u4e00\u4e0b;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u9884\u8a00;
import top.bienvenido.date_24323.\u9897\u7c92\u5ea6;
import top.bienvenido.date_24323.\u98ce\u53e3;

public final class \u683c\u5c40
extends \u66dd\u5149 {
    public static final \u683c\u5c40 \u6293\u624b = new \u683c\u5c40();
    public static final \u5165\u53e3 \u4e2d\u53f0 = new \u5165\u53e3();

    @Override
    public final String \u4e2d\u53f0(Account account) {
        block8: {
            \u8d4b\u80fd \u8d4b\u80fd2;
            if (account == null) {
                return null;
            }
            Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
            while (true) {
                if (!iterator.hasNext()) break block8;
                \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
                if (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account)) continue;
                break;
            }
            try {
                return \u8d4b\u80fd2.\u6293\u624b;
            }
            catch (Exception exception) {}
        }
        return null;
    }

    @Override
    public final String \u4e2d\u53f0(Account account, String string) {
        if (account != null && string != null) {
            block8: {
                \u8d4b\u80fd \u8d4b\u80fd2;
                Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
                while (true) {
                    if (!iterator.hasNext()) break block8;
                    \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
                    if (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account)) continue;
                    break;
                }
                try {
                    return (String)\u8d4b\u80fd2.\u4e2d\u53f0.get(string);
                }
                catch (Exception exception) {}
            }
            return null;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final AuthenticatorDescription[] \u843d\u5730() {
        \u9884\u8a00 \u9884\u8a002;
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        try {
            arrayList = new ArrayList();
            Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
            while (iterator.hasNext()) {
                \u9884\u8a002 = (\u9884\u8a00)((Object)\u683c\u5c40.\u4e2d\u53f0.\u6293\u624b.get(((\u8d4b\u80fd)iterator.next()).\u8d4b\u80fd.type));
                if (\u9884\u8a002 == null) continue;
            }
        }
        catch (Exception exception) {
            return new AuthenticatorDescription[0];
        }
        {
            arrayList2.add(\u9884\u8a002);
            continue;
        }
        return arrayList2.toArray(new AuthenticatorDescription[0]);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Account[] \u8ddf\u8fdb(String string) {
        ArrayList arrayList;
        ArrayList arrayList2 = arrayList;
        try {
            arrayList = new ArrayList();
            for (\u8d4b\u80fd \u8d4b\u80fd2 : \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd) {
                if (string != null && !Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd.type, (Object)string)) continue;
            }
        }
        catch (Exception exception) {
            return new Account[0];
        }
        {
            \u8d4b\u80fd \u8d4b\u80fd2;
            arrayList2.add(\u8d4b\u80fd2.\u8d4b\u80fd);
            continue;
        }
        return arrayList2.toArray(new Account[0]);
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, Account account, String[] stringArray) {
        if (iBinder != null && account != null && stringArray != null) {
            try {
                new \u6709\u98ce\u9669(IAccountManagerResponse.Stub.asInterface((IBinder)iBinder), account, stringArray).\u5e73\u53f0();
                return;
            }
            catch (Throwable throwable) {}
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(IBinder var1_1, String var2_2, String[] var3_3) {
        if (var1_1 == null) return;
        if (var2_2 == null) {
            return;
        }
        if (var3_3 == null) ** GOTO lbl-1000
        try {
            if (var3_3.length != 0) {
                new \u4fc3\u6d3b(IAccountManagerResponse.Stub.asInterface((IBinder)var1_1), var2_2, var3_3).\u5e73\u53f0();
                return;
            }
        }
        catch (Throwable v0) {
            return;
        }
lbl-1000:
        // 2 sources

        {
            v1 = var1_1;
            this /* !! */  = this /* !! */ .\u8ddf\u8fdb(var2_2);
        }
        var1_1 = v2;
        {
            v3 = this /* !! */ ;
            var1_1();
            this /* !! */  = "accounts";
            v2.putParcelableArray((String)this /* !! */ , (Parcelable[])v3);
            try {
                IAccountManagerResponse.Stub.asInterface((IBinder)v1).onResult((Bundle)var1_1);
                return;
            }
            catch (Exception v4) {
                return;
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u6293\u624b(IBinder iBinder, String string, String[] stringArray) {
        block6: {
            if (iBinder == null) return;
            if (string == null) {
                return;
            }
            if (stringArray != null) {
                \u89c4\u6a21 \u89c4\u6a212;
                if (stringArray.length == 0) break block6;
                Object object = \u89c4\u6a212;
                \u89c4\u6a212 = new \u89c4\u6a21(iBinder);
                new \u4fc3\u6d3b((IAccountManagerResponse)object, string, stringArray).\u5e73\u53f0();
                return;
            }
        }
        try {
            \u683c\u5c40.\u8d4b\u80fd(iBinder, object.\u8ddf\u8fdb(string));
            return;
        }
        catch (Throwable throwable) {
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, Account account, boolean bl) {
        if (iBinder != null && account != null) {
            try {
                new \u8fc7\u4e00\u4e0b(IAccountManagerResponse.Stub.asInterface((IBinder)iBinder), account, bl).\u5e73\u53f0();
                return;
            }
            catch (Throwable throwable) {}
        }
    }

    @Override
    public final boolean \u8d4b\u80fd(Account account) {
        if (account == null) {
            return false;
        }
        return \u683c\u5c40.\u95ed\u73af(account);
    }

    @Override
    public final void \u8d4b\u80fd(String string, String string2) {
        block9: {
            if (string != null && string2 != null) {
                \u8d4b\u80fd \u8d4b\u80fd2;
                \u5165\u53e3 \u5165\u53e32 = \u4e2d\u53f0;
                \u5165\u53e32.\u4e2d\u53f0.\u8d4b\u80fd.\u8d4b\u80fd(string, string2);
                Iterator iterator = \u5165\u53e32.\u8d4b\u80fd.iterator();
                while (true) {
                    if (!iterator.hasNext()) break block9;
                    \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
                    if (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd.type, (Object)string)) continue;
                    break;
                }
                try {
                    if (!\u8d4b\u80fd2.\u95ed\u73af.values().remove(string2)) break block9;
                }
                catch (Exception exception) {}
                \u683c\u5c40.\u5bf9\u6807();
                return;
            }
        }
    }

    @Override
    public final String \u6293\u624b(Account account, String string) {
        if (account != null && string != null) {
            block8: {
                \u8d4b\u80fd \u8d4b\u80fd2;
                Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
                while (true) {
                    if (!iterator.hasNext()) break block8;
                    \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
                    if (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account)) continue;
                    break;
                }
                try {
                    return (String)\u8d4b\u80fd2.\u95ed\u73af.get(string);
                }
                catch (Exception exception) {}
            }
            return null;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u6293\u624b(Account account, String string, String string2) {
        Object object;
        block7: {
            if (account == null) return;
            if (string == null) {
                return;
            }
            try {
                \u8d4b\u80fd \u8d4b\u80fd2;
                Object object2 = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
                do {
                    if (!object2.hasNext()) return;
                    \u8d4b\u80fd2 = (\u8d4b\u80fd)object2.next();
                } while (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account));
                object2 = \u8d4b\u80fd2.\u95ed\u73af;
                if (string2 != null) break block7;
                object = ((\u515c\u5e95)object2).remove(string);
            }
            catch (Exception exception) {
                return;
            }
        }
        object = ((\u515c\u5e95)object2).put(string, string2);
        \u683c\u5c40.\u5bf9\u6807();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(Account account, String string) {
        if (account == null) {
            return;
        }
        try {
            \u8d4b\u80fd \u8d4b\u80fd2;
            Object object = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
            do {
                if (!object.hasNext()) return;
                \u8d4b\u80fd2 = (\u8d4b\u80fd)object.next();
            } while (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account));
            \u8d4b\u80fd2.\u6293\u624b = string;
            \u8d4b\u80fd2.\u95ed\u73af.clear();
            object = (\u9897\u7c92\u5ea6)\u683c\u5c40.\u4e2d\u53f0.\u4e2d\u53f0.\u8d4b\u80fd.\u6293\u624b.get(account);
            if (object != null) {
                ((\u9897\u7c92\u5ea6)object).\u8d4b\u80fd();
            }
            \u683c\u5c40.\u540c\u6b65();
            return;
        }
        catch (Exception exception) {}
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(Account account, String string, String string2) {
        block8: {
            if (account == null) return;
            if (string == null) {
                return;
            }
            try {
                \u8d4b\u80fd \u8d4b\u80fd2;
                Object object = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
                do {
                    if (!object.hasNext()) return;
                    \u8d4b\u80fd2 = (\u8d4b\u80fd)object.next();
                } while (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account));
                object = \u8d4b\u80fd2.\u4e2d\u53f0;
                if (string2 != null) break block8;
                if (((\u515c\u5e95)object).remove(string) == null) return;
                \u683c\u5c40.\u5bf9\u6807();
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
        ((\u515c\u5e95)object).put(string, string2);
        \u683c\u5c40.\u5bf9\u6807();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(IBinder var1_1, Account var2_2, String var3_4, boolean var4_5, boolean var5_6, Bundle var6_7) {
        block16: {
            block15: {
                if (var1_1 == null) {
                    return;
                }
                try {
                    var1_1 = IAccountManagerResponse.Stub.asInterface((IBinder)var1_1);
                    if (var2_2 == null || var3_4 == null) {
                        var1_1.onError(7, "argument should not be null");
                        return;
                    }
                    var7_8 = \u683c\u5c40.\u4e2d\u53f0;
                    var8_9 = (\u9884\u8a00)var7_8.\u6293\u624b.get(var2_2.type);
                    if (var8_9 == null) break block15;
                }
                catch (Throwable v0) {
                    return;
                }
                if (!var8_9.customTokens) break block15;
                var8_10 = true;
                ** GOTO lbl-1000
            }
            var8_10 = false;
lbl-1000:
            // 2 sources

            {
                if (var8_10 || (this = this.\u6293\u624b(var2_2, var3_4)) == null) ** GOTO lbl-1000
            }
            {
                v1 = var1_1;
            }
            var1_1 = v2;
            {
                v3 = var1_1;
                v3();
                v3.putString("authtoken", (String)this);
                this = "authAccount";
                var1_1.putString((String)this, var2_2.name);
                this = "accountType";
                v2.putString((String)this, var2_2.type);
                try {
                    v1.onResult(v2);
                    return;
                }
                catch (Exception v4) {
                    return;
                }
            }
lbl-1000:
            // 1 sources

            {
                if (!var8_10 || (this = var7_8.\u4e2d\u53f0.\u8d4b\u80fd(var2_2, var3_4)) == null) break block16;
            }
            {
                v5 = var1_1;
            }
            var1_1 = v6;
            v7 = this;
            v8 = this;
            var1_1();
            this = "authtoken";
            var1_1.putString((String)this, v8.\u8d4b\u80fd);
            this = "android.accounts.expiry";
            var2_3 = v7.\u6293\u624b;
            var1_1.putLong((String)this, var2_3);
            this = "authAccount";
            var1_1.putString((String)this, var2_2.name);
            this = "accountType";
            v6.putString((String)this, var2_2.type);
            {
                v5.onResult((Bundle)var1_1);
                return;
            }
        }
        v9 = var2_2;
        this = v9.type;
        var7_8 = v9.name;
        new \u573a\u666f((IAccountManagerResponse)var1_1, var5_6, var2_2, var3_4, var6_7, var8_10, var4_5, (String)this, (String)var7_8).\u5e73\u53f0();
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, String string, String string2, String[] stringArray, boolean bl, Bundle bundle) {
        if (iBinder != null && string != null) {
            try {
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)iBinder);
            }
            catch (Throwable throwable) {}
            new \u6253\u6cd5(string, bl, string2, stringArray, bundle, (IAccountManagerResponse)\u683c\u5c402).\u5e73\u53f0();
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder object, Account account, String string, boolean bl, Bundle bundle) {
        if (object != null && account != null) {
            Account account2;
            Account account3;
            try {
                Account account4 = account;
                account3 = account4;
                account2 = account4;
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)object);
            }
            catch (Throwable throwable) {}
            object = account3.type;
            String string2 = account2.name;
            new \u7ef4\u5ea6(bl, account, string, bundle, (IAccountManagerResponse)\u683c\u5c402, (String)object, string2).\u5e73\u53f0();
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, String string, boolean bl) {
        if (iBinder != null && string != null) {
            try {
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)iBinder);
            }
            catch (Throwable throwable) {}
            new \u523a\u6fc0(string, bl, (IAccountManagerResponse)\u683c\u5c402).\u5e73\u53f0();
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder object, Account account, Bundle bundle, boolean bl) {
        if (object != null && account != null) {
            Account account2;
            Account account3;
            try {
                Account account4 = account;
                account3 = account4;
                account2 = account4;
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)object);
            }
            catch (Throwable throwable) {}
            object = account3.type;
            String string = account2.name;
            new \u73a9\u6cd5(bl, account, bundle, (IAccountManagerResponse)\u683c\u5c402, (String)object, string).\u5e73\u53f0();
            return;
        }
    }

    @Override
    public final boolean \u6293\u624b(Account account) {
        block8: {
            if (account == null) {
                return false;
            }
            Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
            while (true) {
                if (!iterator.hasNext()) break block8;
                \u8d4b\u80fd \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
                if (!Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd, (Object)account)) continue;
                break;
            }
            try {
                \u8d4b\u80fd2.\u843d\u5730 = System.currentTimeMillis();
                \u683c\u5c40.\u5bf9\u6807();
                return true;
            }
            catch (Exception exception) {}
        }
        return false;
    }

    @Override
    public final void \u8d4b\u80fd(IBinder iBinder, String string, String string2) {
        if (string != null && string2 != null) {
            try {
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)iBinder);
            }
            catch (Throwable throwable) {}
            new \u6e20\u9053(string, string2, (IAccountManagerResponse)\u683c\u5c402).\u5e73\u53f0();
            return;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd(IBinder var1_1, Account var2_2, String var3_3) {
        if (var2_2 == null) {
            return;
        }
        if (var3_3 == null) return;
        try {
            if (var3_3.length() > 200) {
                return;
            }
            this = null;
lbl8:
            // 2 sources

            for (\u8d4b\u80fd var5_5 : \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd) {
                ** GOTO lbl-1000
            }
            ** GOTO lbl-1000
        }
        catch (Throwable v0) {
            return;
        }
lbl-1000:
        // 1 sources

        {
            if (!Intrinsics.areEqual((Object)var5_5.\u8d4b\u80fd, (Object)var2_2)) ** GOTO lbl8
            v1 = var5_5;
        }
        this = v2;
        {
            v1.\u8d4b\u80fd = new Account(var3_3, var2_2.type);
            if ((var2_2 = (\u9897\u7c92\u5ea6)\u683c\u5c40.\u4e2d\u53f0.\u4e2d\u53f0.\u8d4b\u80fd.\u6293\u624b.get(var2_2)) == null) ** GOTO lbl19
        }
        {
            var2_2.\u8d4b\u80fd();
lbl19:
            // 2 sources

            \u683c\u5c40.\u540c\u6b65();
        }
lbl-1000:
        // 2 sources

        {
            v3 = this;
        }
        var2_2 = v4;
        {
            v4 = new Bundle();
            var3_3 = "authAccount";
            var4_4 = v3 != null ? this.name : null;
            var2_2.putString(var3_3, var4_4);
            var3_3 = "accountType";
            this = this != null ? this.type : null;
            var2_2.putString(var3_3, (String)this);
            this = IAccountManagerResponse.Stub.asInterface((IBinder)var1_1);
            if (this == null) return;
        }
        {
            this.onResult((Bundle)var2_2);
            return;
        }
    }

    @Override
    public final void \u8d4b\u80fd(IBinder object, Account account) {
        if (object != null && account != null) {
            Account account2;
            Account account3;
            try {
                Account account4 = account;
                account3 = account4;
                account2 = account4;
                \u683c\u5c40 \u683c\u5c402 = IAccountManagerResponse.Stub.asInterface((IBinder)object);
            }
            catch (Throwable throwable) {}
            object = account3.type;
            String string = account2.name;
            new \u7ebd\u5e26((IAccountManagerResponse)\u683c\u5c402, account, (String)object, string).\u5e73\u53f0();
            return;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final boolean \u8d4b\u80fd(Account var1_1, String var2_2, Bundle var3_3, Map var4_4) {
        block13: {
            if (var1_1 == null) {
                return false;
            }
            this = null;
            try {
                for (\u8d4b\u80fd var5_5 : \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd) {
                    if (!Intrinsics.areEqual((Object)var5_5.\u8d4b\u80fd, (Object)var1_1)) continue;
                    this = var5_5;
                    break;
                }
                if (this != null) break block13;
            }
            catch (Exception v0) {
                return true;
            }
            this = v1;
            v1 = new \u8d4b\u80fd((Account)var1_1);
            \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.add(this);
        }
        this.\u6293\u624b = var2_2;
        if (var3_3 != null) {
            var1_1 = var3_3.keySet().iterator();
        }
        ** GOTO lbl-1000
        while (var1_1.hasNext()) {
            v2 = var3_3;
            {
                var2_2 = (String)var1_1.next();
                var4_4 = v2.get(var2_2);
                if (!(var4_4 instanceof String)) continue;
                this.\u4e2d\u53f0.put(var2_2, var4_4);
            }
        }
lbl-1000:
        // 2 sources

        {
            \u683c\u5c40.\u540c\u6b65();
            return true;
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Account[] \u7ed9\u5230() {
        ArrayList<Account> arrayList;
        Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd;
        ArrayList<Account> arrayList2 = arrayList;
        try {
            arrayList = new ArrayList<Account>(CollectionsKt.collectionSizeOrDefault((Iterable)((Object)iterator), (int)10));
            iterator = ((ArrayList)((Object)iterator)).iterator();
            while (iterator.hasNext()) {
                arrayList2.add(((\u8d4b\u80fd)iterator.next()).\u8d4b\u80fd);
            }
        }
        catch (Exception exception) {
            return new Account[0];
        }
        {
            continue;
        }
        return arrayList2.toArray(new Account[0]);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final HashMap \u54cd\u5e94(String iterator, String string) {
        block7: {
            HashMap hashMap;
            if (iterator == null) {
                return new HashMap();
            }
            Object object = hashMap;
            try {
                hashMap = new HashMap();
                iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
                break block7;
            }
            catch (Exception exception) {}
            if (string == null) {
                string = "";
            }
            Object object2 = object;
            object2(string, "name");
            object = TuplesKt.to((Object)object2, (Object)1);
            return MapsKt.hashMapOf((Pair[])new Pair[]{object});
        }
        while (iterator.hasNext()) {
            \u8d4b\u80fd \u8d4b\u80fd2 = (\u8d4b\u80fd)iterator.next();
            if (string != null && !Intrinsics.areEqual((Object)\u8d4b\u80fd2.\u8d4b\u80fd.type, (Object)string)) continue;
            ((HashMap)object).put(\u8d4b\u80fd2.\u8d4b\u80fd, 1);
        }
        return object;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u54cd\u5e94() {
        \u515c\u5e95 \u515c\u5e952;
        ArrayList arrayList;
        File file;
        Object object;
        \u9884\u8a00 \u9884\u8a002;
        Object object2;
        \u515c\u5e95 \u515c\u5e953;
        block18: {
            \u515c\u5e95 \u515c\u5e954;
            \u515c\u5e953 = \u515c\u5e954;
            \u515c\u5e954 = new \u515c\u5e95(0);
            try {
                object2 = \u4e32\u8054.\u8d4b\u80fd().iterator();
                while (object2.hasNext()) {
                    \u9884\u8a002 = \u4e32\u8054.\u8d4b\u80fd((ResolveInfo)object2.next());
                    object = \u9884\u8a002 != null ? \u9884\u8a002.type : null;
                    if (object == null) continue;
                    \u515c\u5e953.put(object, (Object)\u9884\u8a002);
                }
            }
            catch (Exception exception) {}
            if (\u515c\u5e953.isEmpty()) break block18;
            \u683c\u5c40.\u4e2d\u53f0.\u6293\u624b = \u515c\u5e953;
        }
        object2 = file;
        if (!new File(\u98ce\u53e3.\u8d4b\u80fd.getCacheDir(), "mundo_legacy_accounts.bin").exists()) return;
        object2 = FilesKt.readBytes((File)object2);
        \u9884\u8a002 = Parcel.obtain();
        Object object3 = object2;
        int n = 0;
        \u9884\u8a002.unmarshall((byte[])object3, n, ((Object)object3).length);
        \u9884\u8a002.setDataPosition(0);
        n = \u9884\u8a002.readInt();
        object = arrayList;
        try {
            arrayList = new ArrayList(n);
            Iterator iterator = RangesKt.until((int)0, (int)n).iterator();
            while (iterator.hasNext()) {
                \u515c\u5e952 = \u515c\u5e953;
                ((IntIterator)iterator).nextInt();
            }
        }
        catch (Exception exception) {}
        {
            \u8d4b\u80fd \u8d4b\u80fd2;
            \u8d4b\u80fd \u8d4b\u80fd3 = \u8d4b\u80fd2;
            try {
                if (!\u515c\u5e952.containsKey(new \u8d4b\u80fd((Parcel)\u9884\u8a002).\u8d4b\u80fd.type)) continue;
                ((ArrayList)object).add(\u8d4b\u80fd3);
            }
            catch (Throwable throwable) {
            }
            continue;
        }
        \u9884\u8a002.recycle();
        \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd = object;
        return;
    }

    /*
     * Exception decompiling
     */
    public static final void \u8fed\u4ee3() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 5[TRYBLOCK] [5 : 45->48)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u5bf9\u9f50() {
        Intent intent;
        block8: {
            try {
                // empty try
            }
            catch (Throwable throwable) {}
            if (!\u62bd\u8c61.\u843d\u5730) break block8;
            \u6293\u624b.getClass();
            \u5408\u529b.\u6293\u624b.\u6293\u624b(new Intent("android.accounts.action.VISIBLE_ACCOUNTS_CHANGED").setFlags(0x40000000), null);
        }
        \u6293\u624b.getClass();
        Intent intent2 = intent;
        try {
            intent = new Intent("android.accounts.LOGIN_ACCOUNTS_CHANGED");
            \u5408\u529b.\u6293\u624b.\u6293\u624b(intent2, null);
        }
        finally {
            return;
        }
    }

    public static void \u5bf9\u6807() {
        \u964d\u7ea7.\u6293\u624b.execute(\u683c\u5c40::\u8fed\u4ee3);
    }

    public static void \u8d4b\u80fd(IBinder iBinder, Account[] accountArray) {
        block3: {
            try {
                iBinder = IAccountManagerResponse.Stub.asInterface((IBinder)iBinder);
                if (iBinder == null) break block3;
            }
            catch (Throwable throwable) {}
            \u683c\u5c40.\u8d4b\u80fd((IAccountManagerResponse)iBinder, accountArray);
            return;
        }
    }

    public static void \u8d4b\u80fd(IAccountManagerResponse iAccountManagerResponse, Account[] accountArray) {
        Bundle bundle;
        if (accountArray.length == 0) {
            Bundle bundle2;
            IAccountManagerResponse iAccountManagerResponse2 = iAccountManagerResponse;
            iAccountManagerResponse = bundle2;
            bundle2 = new Bundle();
            try {
                iAccountManagerResponse2.onResult((Bundle)iAccountManagerResponse);
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
        IAccountManagerResponse iAccountManagerResponse3 = iAccountManagerResponse;
        iAccountManagerResponse = bundle;
        iAccountManagerResponse();
        iAccountManagerResponse.putString("authAccount", accountArray[0].name);
        bundle.putString("accountType", accountArray[0].type);
        try {
            iAccountManagerResponse3.onResult(bundle);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public static void \u540c\u6b65() {
        \u683c\u5c40.\u5bf9\u6807();
        \u964d\u7ea7.\u6293\u624b.execute(\u683c\u5c40::\u5bf9\u9f50);
    }

    public static void \u5e73\u53f0() {
        \u964d\u7ea7.\u6293\u624b.execute(\u683c\u5c40::\u54cd\u5e94);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean \u95ed\u73af(Account object) {
        try {
            Iterator iterator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
            do {
                if (!iterator.hasNext()) return false;
            } while (!Intrinsics.areEqual((Object)((\u8d4b\u80fd)iterator.next()).\u8d4b\u80fd, (Object)object));
            if ((object = (\u9897\u7c92\u5ea6)\u683c\u5c40.\u4e2d\u53f0.\u4e2d\u53f0.\u8d4b\u80fd.\u6293\u624b.get(object)) != null) {
                ((\u9897\u7c92\u5ea6)object).\u8d4b\u80fd();
            }
            iterator.remove();
            \u683c\u5c40.\u5bf9\u6807();
            return true;
        }
        catch (Exception exception) {
            return false;
        }
    }
}

