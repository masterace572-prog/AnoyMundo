/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IntentFilter
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageParser$IntentInfo
 *  android.content.pm.PackageParser$Service
 *  android.content.pm.PackageParser$ServiceIntentInfo
 */
package top.bienvenido.date_24323;

import android.content.IntentFilter;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageParser;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u5171\u4eab;
import top.bienvenido.date_24323.\u5b9a\u6027;
import top.bienvenido.date_24323.\u5b9a\u91cf;
import top.bienvenido.date_24323.\u7ea6\u675f;

public final class \u5236\u7ea6
extends \u5171\u4eab {
    public final /* synthetic */ \u7ea6\u675f \u6c89\u6dc0;

    public \u5236\u7ea6(\u7ea6\u675f object, ArrayList object2) {
        this.\u6c89\u6dc0 = object;
        object = object2.iterator();
        while (object.hasNext()) {
            object2 = (PackageParser.Service)object.next();
            if (((PackageParser.Service)object2).info == null || (object2 = ((PackageParser.Service)object2).intents) == null) continue;
            object2 = object2.iterator();
            while (object2.hasNext()) {
                this.\u8d4b\u80fd((IntentFilter)((PackageParser.ServiceIntentInfo)object2.next()));
            }
        }
    }

    @Override
    public final Object \u8d4b\u80fd(IntentFilter intentFilter, int n, int n2) {
        \u5236\u7ea6 \u5236\u7ea62 = \u5236\u7ea63;
        \u5236\u7ea6 \u5236\u7ea63 = (PackageParser.ServiceIntentInfo)intentFilter;
        return \u7ea6\u675f.\u8d4b\u80fd(\u5236\u7ea62.\u6c89\u6dc0, (ComponentInfo)((PackageParser.ServiceIntentInfo)\u5236\u7ea63).service.info, new \u5b9a\u91cf((Object)\u5b9a\u6027.\u8d4b\u80fd), (PackageParser.IntentInfo)\u5236\u7ea63, n2, n);
    }

    @Override
    public final int \u6293\u624b(IntentFilter intentFilter) {
        return ((PackageParser.ServiceIntentInfo)intentFilter).service.info.name.hashCode();
    }
}

