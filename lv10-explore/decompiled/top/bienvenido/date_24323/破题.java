/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IntentFilter
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageParser$Activity
 *  android.content.pm.PackageParser$ActivityIntentInfo
 *  android.content.pm.PackageParser$IntentInfo
 */
package top.bienvenido.date_24323;

import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageParser;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u5171\u4eab;
import top.bienvenido.date_24323.\u51fb\u7a7f;
import top.bienvenido.date_24323.\u7834\u51b0;
import top.bienvenido.date_24323.\u7ea6\u675f;

public final class \u7834\u9898
extends \u5171\u4eab {
    public final /* synthetic */ \u7ea6\u675f \u6c89\u6dc0;

    public \u7834\u9898(\u7ea6\u675f object, ArrayList object2) {
        this.\u6c89\u6dc0 = object;
        object = object2.iterator();
        while (object.hasNext()) {
            object2 = (PackageParser.Activity)object.next();
            if (((PackageParser.Activity)object2).info == null || (object2 = ((PackageParser.Activity)object2).intents) == null) continue;
            object2 = object2.iterator();
            while (object2.hasNext()) {
                this.\u8d4b\u80fd((IntentFilter)((PackageParser.ActivityIntentInfo)object2.next()));
            }
        }
    }

    @Override
    public final Object \u8d4b\u80fd(IntentFilter intentFilter, int n, int n2) {
        \u7834\u9898 \u7834\u98982 = \u7834\u98983;
        \u7834\u9898 \u7834\u98983 = (PackageParser.ActivityIntentInfo)intentFilter;
        return \u7ea6\u675f.\u8d4b\u80fd(\u7834\u98982.\u6c89\u6dc0, (ComponentInfo)((PackageParser.ActivityIntentInfo)\u7834\u98983).activity.info, new \u51fb\u7a7f((Object)\u7834\u51b0.\u8d4b\u80fd), (PackageParser.IntentInfo)\u7834\u98983, n2, n);
    }

    @Override
    public final int \u6293\u624b(IntentFilter object) {
        \u7834\u9898 \u7834\u98982 = ((PackageParser.ActivityIntentInfo)object).activity.info;
        object = ((ActivityInfo)\u7834\u98982).targetActivity;
        if (object == null) {
            object = ((ActivityInfo)\u7834\u98982).name;
        }
        return ((String)object).hashCode();
    }
}

