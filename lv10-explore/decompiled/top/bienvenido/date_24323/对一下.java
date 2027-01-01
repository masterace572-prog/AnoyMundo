/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IntentFilter
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.content.IntentFilter;
import android.os.IBinder;
import java.util.AbstractList;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u54c1\u724c;

public final class \u5bf9\u4e00\u4e0b
extends ArrayList {
    public final IBinder \u8d4b\u80fd;
    public final \u54c1\u724c \u6293\u624b;

    public \u5bf9\u4e00\u4e0b(IBinder iBinder, \u54c1\u724c \u54c1\u724c2) {
        this.\u8d4b\u80fd = iBinder;
        this.\u6293\u624b = \u54c1\u724c2;
    }

    @Override
    public final boolean equals(Object object) {
        return this == object;
    }

    @Override
    public final int hashCode() {
        return System.identityHashCode(this);
    }

    public final boolean \u8d4b\u80fd(IntentFilter intentFilter) {
        int n = super.size();
        block0: for (int i = 0; i < n; ++i) {
            int n2;
            IntentFilter intentFilter2 = (IntentFilter)((AbstractList)this).get(i);
            int n3 = intentFilter2.countActions();
            if (n3 != intentFilter.countActions()) continue;
            for (n2 = 0; n2 < n3; ++n2) {
                if (!intentFilter.hasAction(intentFilter2.getAction(n2))) continue block0;
            }
            n3 = intentFilter2.countCategories();
            if (n3 != intentFilter.countCategories()) continue;
            for (n2 = 0; n2 < n3; ++n2) {
                if (!intentFilter.hasCategory(intentFilter2.getCategory(n2))) continue block0;
            }
            if (intentFilter2.countDataTypes() != intentFilter.countDataTypes() || (n3 = intentFilter2.countDataSchemes()) != intentFilter.countDataSchemes()) continue;
            for (n2 = 0; n2 < n3; ++n2) {
                if (!intentFilter.hasDataScheme(intentFilter2.getDataScheme(n2))) continue block0;
            }
            if (intentFilter2.countDataAuthorities() != intentFilter.countDataAuthorities() || intentFilter2.countDataPaths() != intentFilter.countDataPaths() || intentFilter2.countDataSchemeSpecificParts() != intentFilter.countDataSchemeSpecificParts()) continue;
            return true;
        }
        return false;
    }
}

