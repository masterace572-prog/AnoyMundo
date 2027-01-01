/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.IBinder
 *  android.os.IBinder$DeathRecipient
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.IBinder;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u5ef6\u671f;
import top.bienvenido.date_24323.\u6392\u671f;

public final class \u5f39\u7a97 {
    public final String \u8d4b\u80fd;
    public final ArrayList \u6293\u624b;
    public final ArrayList \u4e2d\u53f0;

    public \u5f39\u7a97(String string) {
        ArrayList arrayList;
        ArrayList arrayList2;
        Object object = arrayList2;
        arrayList2 = new ArrayList();
        v1.\u6293\u624b = object;
        object = arrayList;
        arrayList = new ArrayList();
        v1.\u4e2d\u53f0 = object;
        v1.\u8d4b\u80fd = string;
    }

    public final boolean \u8d4b\u80fd(IBinder iBinder) {
        int n;
        int n2 = this.\u6293\u624b.size();
        for (n = 0; n < n2; ++n) {
            if (!((\u5f39\u7a97)this.\u6293\u624b.get(n)).\u8d4b\u80fd(iBinder)) continue;
            this.\u6293\u624b.remove(n);
            --n;
            --n2;
        }
        n2 = this.\u4e2d\u53f0.size();
        for (n = 0; n < n2; ++n) {
            \u5ef6\u671f \u5ef6\u671f2 = (\u5ef6\u671f)this.\u4e2d\u53f0.get(n);
            if (\u5ef6\u671f2.\u8d4b\u80fd != iBinder) continue;
            this.\u4e2d\u53f0.remove(n);
            iBinder.unlinkToDeath((IBinder.DeathRecipient)\u5ef6\u671f2, 0);
            break;
        }
        return this.\u6293\u624b.isEmpty() && this.\u4e2d\u53f0.isEmpty();
    }

    public final void \u8d4b\u80fd(Uri uri, int n, IBinder iBinder, boolean bl, ArrayList arrayList) {
        String string = null;
        int n2 = uri == null ? 0 : uri.getPathSegments().size() + 1;
        if (n >= n2) {
            this.\u8d4b\u80fd(true, iBinder, bl, arrayList);
        } else {
            string = uri != null ? (n == 0 ? uri.getAuthority() : (String)uri.getPathSegments().get(n - 1)) : null;
            this.\u8d4b\u80fd(false, iBinder, bl, arrayList);
        }
        n2 = this.\u6293\u624b.size();
        for (int i = 0; i < n2; ++i) {
            \u5f39\u7a97 \u5f39\u7a972 = (\u5f39\u7a97)this.\u6293\u624b.get(i);
            if (string != null && !\u5f39\u7a972.\u8d4b\u80fd.equals(string)) continue;
            \u5f39\u7a972.\u8d4b\u80fd(uri, n + 1, iBinder, bl, arrayList);
            if (string != null) break;
        }
    }

    public final void \u8d4b\u80fd(Uri uri, int n, IBinder iBinder, boolean bl) {
        \u5f39\u7a97 \u5f39\u7a972;
        int n2 = uri == null ? 0 : uri.getPathSegments().size() + 1;
        if (n == n2) {
            this.\u4e2d\u53f0.add(new \u5ef6\u671f(this, iBinder, bl));
            return;
        }
        String string = uri != null ? (n == 0 ? uri.getAuthority() : (String)uri.getPathSegments().get(n - 1)) : null;
        int n3 = this.\u6293\u624b.size();
        for (int i = 0; i < n3; ++i) {
            \u5f39\u7a97 \u5f39\u7a973 = (\u5f39\u7a97)this.\u6293\u624b.get(i);
            if (!\u5f39\u7a973.\u8d4b\u80fd.equals(string)) continue;
            \u5f39\u7a973.\u8d4b\u80fd(uri, n + 1, iBinder, bl);
            return;
        }
        \u5f39\u7a97 \u5f39\u7a974 = \u5f39\u7a972;
        \u5f39\u7a974(string);
        this.\u6293\u624b.add(\u5f39\u7a974);
        \u5f39\u7a972.\u8d4b\u80fd(uri, n + 1, iBinder, bl);
    }

    public final void \u8d4b\u80fd(boolean bl, IBinder iBinder, boolean bl2, ArrayList arrayList) {
        int n = this.\u4e2d\u53f0.size();
        for (int i = 0; i < n; ++i) {
            \u6392\u671f \u6392\u671f2;
            Object object = (\u5ef6\u671f)this.\u4e2d\u53f0.get(i);
            IBinder iBinder2 = ((\u5ef6\u671f)object).\u8d4b\u80fd;
            if (iBinder2 == iBinder && !bl2 || !bl && !((\u5ef6\u671f)object).\u6293\u624b) continue;
            object = \u6392\u671f2;
            \u6392\u671f2 = new \u6392\u671f(this, iBinder2, bl2);
            arrayList.add(object);
        }
    }
}

