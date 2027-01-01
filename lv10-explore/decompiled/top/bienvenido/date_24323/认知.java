/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.Activity
 *  android.content.Intent
 *  android.os.Bundle
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import kotlin.Unit;
import top.bienvenido.date_24323.\u5e03\u5c40;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6587\u6848;
import top.bienvenido.date_24323.\u6d1e\u5bdf;
import top.bienvenido.date_24323.\u805a\u5408;

public abstract class \u8ba4\u77e5
extends Activity {
    public static final Unit \u8d4b\u80fd(Intent intent, String string, \u5e03\u5c40 \u5e03\u5c402) {
        \u5e03\u5c402.\u8d4b\u80fd(intent, string);
        return Unit.INSTANCE;
    }

    public final void onCreate(Bundle bundle) {
        \u8ba4\u77e5 \u8ba4\u77e52 = this;
        super.onCreate(null);
        \u8ba4\u77e52.finishAndRemoveTask();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void onDestroy() {
        \u8ba4\u77e5 \u8ba4\u77e52 = \u8ba4\u77e53;
        super.onDestroy();
        try {
            String string;
            \u8ba4\u77e5 \u8ba4\u77e53 = \u8ba4\u77e52.getIntent();
            if (\u62bd\u8c61.\u5e73\u53f0) {
                \u6d1e\u5bdf.\u8d4b\u80fd();
            }
            try {
                string = \u8ba4\u77e53.getStringExtra("user");
            }
            catch (Exception exception) {
                string = null;
            }
            if (string == null) {
                return;
            }
            \u8ba4\u77e53 = \u805a\u5408.\u8d4b\u80fd((Intent)\u8ba4\u77e53);
            if (\u8ba4\u77e53 == null) return;
            \u8ba4\u77e53 = (Intent)\u8ba4\u77e53.getFirst();
            if (\u8ba4\u77e53 == null) return;
            Unit cfr_ignored_0 = (Unit)\u6587\u6848.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u8ba4\u77e5.\u8d4b\u80fd((Intent)\u8ba4\u77e53, string, arg_0));
        }
        finally {
            return;
        }
    }
}

