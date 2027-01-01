/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.os.Bundle
 *  android.os.IBinder
 *  android.os.Parcelable
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcelable;

public abstract class \u6536\u53e3 {
    public static Intent \u8d4b\u80fd(IBinder iBinder, Intent intent) {
        Intent intent2;
        Intent intent3 = intent2;
        intent2 = new Intent();
        if (intent != null) {
            intent3.putExtra("mundo_base_bundle", (Parcelable)intent);
        }
        if (iBinder != null) {
            Bundle bundle;
            Intent intent4 = intent3;
            intent = bundle;
            new Bundle().putBinder("mundo_base_string", iBinder);
            intent4.putExtras((Bundle)intent);
            return intent4;
        }
        return intent3;
    }

    public static IBinder \u8d4b\u80fd(Intent intent, Intent intent2) {
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            if ((intent = (Intent)intent.getParcelableExtra("mundo_base_bundle")) != null) {
                try {
                    intent2.fillIn(intent, -1);
                }
                catch (Exception exception) {}
            }
            return bundle.getBinder("mundo_base_string");
        }
        return null;
    }
}

