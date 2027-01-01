/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ComponentName
 *  android.content.Intent
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Parcelable
 *  kotlin.Triple
 */
package top.bienvenido.date_24323;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcelable;
import kotlin.Triple;
import top.bienvenido.date_24323.\u5fc3\u529b;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.manifest.MundoActivity$Companion$STUB;
import top.bienvenido.mundo.manifest.MundoReceiver;

public abstract class \u805a\u5408 {
    public static Intent \u8d4b\u80fd(Intent intent, int n, \u5fc3\u529b \u5fc3\u529b2, boolean bl, String string) {
        Bundle bundle;
        ComponentName componentName;
        Intent intent2;
        String string2 = MundoActivity.Companion.STUB.class.getName() + n;
        Intent intent3 = intent2;
        intent2 = new Intent();
        String string3 = \u98ce\u53e3.\u6293\u624b;
        if (bl) {
            string2 = string2 + "H";
        }
        ComponentName componentName2 = componentName;
        componentName2(string3, string2);
        string2 = intent3.setComponent(componentName2);
        intent3 = bundle;
        new Bundle().putParcelable("android.intent.extra.INTENT", (Parcelable)intent);
        intent3.putBinder(\u5fc3\u529b.class.getName(), (IBinder)\u5fc3\u529b2);
        if (string != null) {
            intent3.putString(String.class.getName(), string);
        }
        Intent intent4 = intent3;
        intent4.putString("user", \u5fc3\u529b2.\u4e2d\u53f0.\u4e2d\u53f0);
        return string2.putExtras((Bundle)intent4).setType(String.valueOf(intent.filterHashCode()));
    }

    public static Intent \u8d4b\u80fd(Intent intent, String string) {
        if (intent.getComponent() == null && intent.getPackage() == null) {
            return null;
        }
        String string2 = \u98ce\u53e3.\u6293\u624b;
        intent = new Intent(string2 + ".mundo.receiver.stub").setComponent(new ComponentName(string2, MundoReceiver.class.getName())).putExtra("android.intent.extra.INTENT", (Parcelable)intent);
        if (string != null) {
            Intent intent2 = intent;
            intent2.putExtra(String.class.getName(), string);
            return intent2;
        }
        return intent;
    }

    public static Triple \u8d4b\u80fd(Intent intent) {
        Triple triple;
        Intent intent2;
        block7: {
            block6: {
                try {
                    intent = intent.getExtras();
                    if (intent != null) break block6;
                    return null;
                }
                catch (Exception exception) {
                    return null;
                }
            }
            Intent intent3 = intent;
            intent2 = (Intent)intent3.getParcelable("android.intent.extra.INTENT");
            if (intent2 != null) break block7;
            return null;
        }
        Triple triple2 = triple;
        Triple triple3 = triple2;
        Triple triple4 = triple2;
        Intent intent4 = intent2;
        Intent intent5 = intent;
        Intent intent6 = intent5;
        intent = intent5.getBinder(\u5fc3\u529b.class.getName());
        triple3((Object)intent4, (Object)intent, (Object)intent6.getString(String.class.getName()));
        return triple4;
    }
}

