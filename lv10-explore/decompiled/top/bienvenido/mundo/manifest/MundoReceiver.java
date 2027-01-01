/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.BroadcastReceiver
 *  android.content.Context
 *  android.content.Intent
 *  kotlin.Metadata
 */
package top.bienvenido.mundo.manifest;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import kotlin.Metadata;
import top.bienvenido.date_24323.\u5408\u529b;

@Metadata(mv={2, 2, 0}, k=1, d1={"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003\u00a8\u0006\u0004"}, d2={"Ltop/bienvenido/mundo/manifest/MundoReceiver;", "Landroid/content/BroadcastReceiver;", "<init>", "()V", "mundo"}, xi=48)
public final class MundoReceiver
extends BroadcastReceiver {
    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void onReceive(Context context, Intent object) {
        block6: {
            try {
                \u5408\u529b \u5408\u529b2 = \u5408\u529b.\u6293\u624b;
                if (object == null) return;
                context = (Intent)object.getParcelableExtra("android.intent.extra.INTENT");
                if (context == null) {
                    return;
                }
                if ((object = object.getStringExtra(String.class.getName())) != null) break block6;
                object = "0";
            }
            catch (Exception exception) {
                return;
            }
        }
        \u5408\u529b2.\u6293\u624b((Intent)context, (String)object);
    }
}

