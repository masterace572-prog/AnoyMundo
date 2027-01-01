/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IntentFilter
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageParser$IntentInfo
 *  android.content.pm.PackageParser$Provider
 *  android.content.pm.PackageParser$ProviderIntentInfo
 */
package top.bienvenido.date_24323;

import android.content.IntentFilter;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageParser;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u5171\u4eab;
import top.bienvenido.date_24323.\u7834\u5708;
import top.bienvenido.date_24323.\u7ea6\u675f;
import top.bienvenido.date_24323.\u89e3\u9898;

public final class \u7834\u5c40
extends \u5171\u4eab {
    public final /* synthetic */ \u7ea6\u675f \u6c89\u6dc0;

    public \u7834\u5c40(\u7ea6\u675f object, ArrayList object2) {
        this.\u6c89\u6dc0 = object;
        object = object2.iterator();
        while (object.hasNext()) {
            object2 = (PackageParser.Provider)object.next();
            if (((PackageParser.Provider)object2).info == null || (object2 = ((PackageParser.Provider)object2).intents) == null) continue;
            object2 = object2.iterator();
            while (object2.hasNext()) {
                this.\u8d4b\u80fd((IntentFilter)((PackageParser.ProviderIntentInfo)object2.next()));
            }
        }
    }

    @Override
    public final Object \u8d4b\u80fd(IntentFilter intentFilter, int n, int n2) {
        \u7834\u5c40 \u7834\u5c402 = \u7834\u5c403;
        \u7834\u5c40 \u7834\u5c403 = (PackageParser.ProviderIntentInfo)intentFilter;
        return \u7ea6\u675f.\u8d4b\u80fd(\u7834\u5c402.\u6c89\u6dc0, (ComponentInfo)((PackageParser.ProviderIntentInfo)\u7834\u5c403).provider.info, new \u89e3\u9898((Object)\u7834\u5708.\u8d4b\u80fd), (PackageParser.IntentInfo)\u7834\u5c403, n2, n);
    }

    @Override
    public final int \u6293\u624b(IntentFilter intentFilter) {
        return ((PackageParser.ProviderIntentInfo)intentFilter).provider.info.name.hashCode();
    }
}

