/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.ContentProvider
 *  android.content.ContentValues
 *  android.content.Context
 *  android.content.Intent
 *  android.database.Cursor
 *  android.net.Uri
 *  android.os.Bundle
 *  android.os.CancellationSignal
 *  android.os.IBinder
 *  android.os.ParcelFileDescriptor
 *  android.os.Process
 */
package top.bienvenido.date_24323;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import top.bienvenido.date_24323.\u4ed8\u8d39;
import top.bienvenido.date_24323.\u5361\u70b9;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u7a7a\u767d;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.mundo.manifest.MundoService$Companion$STUB;

public abstract class \u6d3c\u5730
extends ContentProvider {
    public final boolean onCreate() {
        return true;
    }

    public final ParcelFileDescriptor openFile(Uri uri, String string) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).openFile((Uri)\u6d3c\u57302.getFirst(), string);
            }
            catch (Exception exception) {
                return null;
            }
        }
        return null;
    }

    public final String[] getStreamTypes(Uri uri, String string) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).getStreamTypes((Uri)\u6d3c\u57302.getFirst(), string);
            }
            catch (Exception exception) {
                return null;
            }
        }
        return null;
    }

    public final boolean refresh(Uri uri, Bundle bundle, CancellationSignal cancellationSignal) {
        if (uri == null) {
            return false;
        }
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).refresh((Uri)\u6d3c\u57302.getFirst(), bundle, cancellationSignal);
            }
            catch (Exception exception) {
                return false;
            }
        }
        return false;
    }

    public final Cursor query(Uri uri, String[] stringArray, String string, String[] stringArray2, String string2) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).query((Uri)\u6d3c\u57302.getFirst(), stringArray, string, stringArray2, string2);
            }
            catch (Exception exception) {
                return null;
            }
        }
        return null;
    }

    public final String getType(Uri uri) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).getType((Uri)\u6d3c\u57302.getFirst());
            }
            catch (Exception exception) {
                return null;
            }
        }
        return null;
    }

    public final Uri insert(Uri uri, ContentValues contentValues) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).insert((Uri)\u6d3c\u57302.getFirst(), contentValues);
            }
            catch (Exception exception) {
                return null;
            }
        }
        return null;
    }

    public final int delete(Uri uri, String string, String[] stringArray) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).delete((Uri)\u6d3c\u57302.getFirst(), string, stringArray);
            }
            catch (Exception exception) {
                return 0;
            }
        }
        return 0;
    }

    public final int update(Uri uri, ContentValues contentValues, String string, String[] stringArray) {
        \u6d3c\u5730 \u6d3c\u57302 = \u7a7a\u767d.\u8d4b\u80fd(uri);
        if (\u6d3c\u57302 != null) {
            try {
                return ((ContentProvider)\u6d3c\u57302.getSecond()).update((Uri)\u6d3c\u57302.getFirst(), contentValues, string, stringArray);
            }
            catch (Exception exception) {
                return 0;
            }
        }
        return 0;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public final Bundle call(String string, String string2, Bundle bundle) {
        Object object;
        block15: {
            Intent intent;
            block16: {
                Bundle bundle2;
                Bundle bundle3;
                try {
                    if (\u6c34\u4f4d.\u6c89\u6dc0 != 0) break block15;
                    \u6c34\u4f4d.\u6c89\u6dc0 = Integer.parseInt(string);
                    if (bundle == null) break block16;
                    Bundle bundle4 = bundle;
                    bundle3 = bundle4;
                    bundle2 = bundle4;
                }
                catch (Exception exception) {}
                // empty try
                // empty try
                // empty try
                // empty try
                // empty try
                \u5361\u70b9.\u8d4b\u80fd(bundle3);
                \u4ed8\u8d39.\u8d4b\u80fd = bundle2.getBoolean("mundo_base_bundle", false);
            }
            object = \u98ce\u53e3.\u8d4b\u80fd;
            string = intent;
            intent = new Intent((Context)object, MundoService$Companion$STUB.class);
            object.startService((Intent)string);
        }
        object = \u6bb5\u4f4d.\u6293\u624b;
        // MONITORENTER : object
        \u6bb5\u4f4d.\u4f18\u5316.invoke();
        // empty try
        Bundle bundle5 = new Bundle();
        bundle5.putBinder("user_handler", (IBinder)object);
        bundle5.putBoolean(object.getInterfaceDescriptor(), \u6c34\u4f4d.\u8d4b\u80fd);
        bundle5.putInt("user_pid", Process.myPid());
        return bundle5;
    }
}

