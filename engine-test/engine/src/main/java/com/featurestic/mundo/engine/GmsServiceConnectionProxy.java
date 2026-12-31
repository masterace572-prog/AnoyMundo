// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.content.ComponentName;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;

import java.lang.reflect.Method;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Local Binder backing the proxied {@code IServiceConnection} handed to GMS.
 * It wraps any connection Binder received in the {@code connected()} callback
 * so guest package identity is rewritten before delivery.
 */
public final class GmsServiceConnectionProxy extends Binder {

    private final IInterface localizedInterface;
    private final Object connection;

    public GmsServiceConnectionProxy(IInterface localizedInterface, Object connection) {
        this.localizedInterface = localizedInterface;
        this.connection = connection;
    }

    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
            throws android.os.RemoteException {
        if (code == 1) {
            data.enforceInterface("android.app.IServiceConnection");
            ComponentName name = data.readInt() != 0
                    ? ComponentName.CREATOR.createFromParcel(data) : null;
            IBinder strongBinder = data.readStrongBinder();
            boolean dead = data.readInt() != 0;
            IBinder wrapped = GmsBinderCompat.wrapBinder(strongBinder);
            try {
                Method method = connection.getClass().getMethod("connected",
                        ComponentName.class, IBinder.class, Boolean.TYPE);
                method.setAccessible(true);
                method.invoke(connection, name, wrapped, Boolean.valueOf(dead));
                return true;
            } catch (Throwable ignored) {
                try {
                    Method method = connection.getClass().getMethod("connected",
                            ComponentName.class, IBinder.class);
                    method.setAccessible(true);
                    method.invoke(connection, name, wrapped);
                    return true;
                } catch (Throwable ignored2) {
                }
            }
        }
        return super.onTransact(code, data, reply, flags);
    }

    @Override
    public IInterface queryLocalInterface(String descriptor) {
        if ("android.app.IServiceConnection".equals(descriptor)) {
            return localizedInterface;
        }
        return super.queryLocalInterface(descriptor);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
