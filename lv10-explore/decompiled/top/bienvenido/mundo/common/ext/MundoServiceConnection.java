/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.IBinderSession
 *  android.app.IServiceConnection$Stub
 *  android.content.ComponentName
 *  android.content.ServiceConnection
 *  android.os.IBinder
 *  kotlin.Metadata
 */
package top.bienvenido.mundo.common.ext;

import android.app.IBinderSession;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import kotlin.Metadata;

@Metadata(mv={2, 2, 0}, k=1, d1={"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0011\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0002\u00a2\u0006\u0004\b\u0004\u0010\u0005J5\u0010\u000f\u001a\u00020\u000e2\b\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\t\u001a\u0004\u0018\u00010\b2\b\u0010\u000b\u001a\u0004\u0018\u00010\n2\u0006\u0010\r\u001a\u00020\fH\u0016\u00a2\u0006\u0004\b\u000f\u0010\u0010J+\u0010\u000f\u001a\u00020\u000e2\b\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\t\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0011\u001a\u00020\fH\u0016\u00a2\u0006\u0004\b\u000f\u0010\u0012J#\u0010\u000f\u001a\u00020\u000e2\b\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\t\u001a\u0004\u0018\u00010\bH\u0016\u00a2\u0006\u0004\b\u000f\u0010\u0013\u00a8\u0006\u0014"}, d2={"Ltop/bienvenido/mundo/common/ext/MundoServiceConnection;", "Landroid/app/IServiceConnection$Stub;", "Landroid/content/ServiceConnection;", "serviceConnection", "<init>", "(Landroid/content/ServiceConnection;)V", "Landroid/content/ComponentName;", "name", "Landroid/os/IBinder;", "service", "Landroid/app/IBinderSession;", "iBinderSession", "", "z", "", "connected", "(Landroid/content/ComponentName;Landroid/os/IBinder;Landroid/app/IBinderSession;Z)V", "dead", "(Landroid/content/ComponentName;Landroid/os/IBinder;Z)V", "(Landroid/content/ComponentName;Landroid/os/IBinder;)V", "mundo"}, xi=48)
public class MundoServiceConnection
extends IServiceConnection.Stub {
    public final ServiceConnection \u8d4b\u80fd;

    public MundoServiceConnection(ServiceConnection serviceConnection) {
        this.\u8d4b\u80fd = serviceConnection;
    }

    public void connected(ComponentName componentName, IBinder iBinder, IBinderSession iBinderSession, boolean bl) {
        MundoServiceConnection mundoServiceConnection = mundoServiceConnection.\u8d4b\u80fd;
        if (mundoServiceConnection != null && iBinder != null) {
            mundoServiceConnection.onServiceConnected(componentName, iBinder);
            return;
        }
    }

    public void connected(ComponentName componentName, IBinder iBinder, boolean bl) {
        MundoServiceConnection mundoServiceConnection = mundoServiceConnection.\u8d4b\u80fd;
        if (mundoServiceConnection != null && iBinder != null) {
            mundoServiceConnection.onServiceConnected(componentName, iBinder);
            return;
        }
    }

    public void connected(ComponentName componentName, IBinder iBinder) {
        MundoServiceConnection mundoServiceConnection = mundoServiceConnection.\u8d4b\u80fd;
        if (mundoServiceConnection != null && iBinder != null) {
            mundoServiceConnection.onServiceConnected(componentName, iBinder);
            return;
        }
    }
}

