// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.WeakHashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Compatibility layer for Google Play services' {@code IGmsServiceBroker}.
 *
 * <p>Inside a virtual container GMS still runs in the real host process. Its
 * Binder callbacks cross the process boundary with the guest package name; this
 * helper owns the callback Binder, rewrites guest identity to the host package
 * in transit and manually marshals the {@code getService} request (transaction
 * code 46) when needed.</p>
 *
 * <p>The helper is self-contained and only activates for the GMS broker Binder
 * interface; all other binders pass through untouched.</p>
 */
public final class GmsBinderCompat {

    private static final String BROKER_DESCRIPTOR =
            "com.google.android.gms.common.internal.IGmsServiceBroker";
    private static final int TRANSACTION_GET_SERVICE = 46;

    private static final Map<IBinder, IBinder> WRAPPED_BINDERS =
            Collections.synchronizedMap(new WeakHashMap<IBinder, IBinder>());
    private static final Map<IBinder, IInterface> BROKER_INTERFACES =
            Collections.synchronizedMap(new WeakHashMap<IBinder, IInterface>());

    private GmsBinderCompat() {
    }

    /** Returns the guest class loader, or the current thread class loader. */
    public static ClassLoader classLoader() {
        try {
            if (VirtualProcessBootstrap.getVirtualApplication() != null
                    && VirtualProcessBootstrap.getVirtualApplication().getClassLoader() != null) {
                return VirtualProcessBootstrap.getVirtualApplication().getClassLoader();
            }
        } catch (Throwable ignored) {
        }
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        return loader != null ? loader : GmsBinderCompat.class.getClassLoader();
    }

    /** Wraps a GMS broker IBinder so its local interface and transacts are proxied. */
    public static IBinder wrapBinder(final IBinder raw) {
        if (raw == null) {
            return null;
        }
        boolean isBroker;
        try {
            isBroker = BROKER_DESCRIPTOR.equals(raw.getInterfaceDescriptor());
        } catch (Throwable t) {
            isBroker = false;
        }
        if (!isBroker) {
            return raw;
        }
        IBinder cached = WRAPPED_BINDERS.get(raw);
        if (cached != null) {
            return cached;
        }
        try {
            IBinder wrapper = (IBinder) Proxy.newProxyInstance(
                    GmsBinderCompat.class.getClassLoader(), new Class<?>[]{IBinder.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args)
                                throws Throwable {
                            return invokeOnWrappedBinder(raw, proxyObj, method, args);
                        }
                    });
            WRAPPED_BINDERS.put(raw, wrapper);
            return wrapper;
        } catch (Throwable ignored) {
            return raw;
        }
    }

    private static Object invokeOnWrappedBinder(IBinder raw, Object proxyObj, Method method,
                                                Object[] args) throws Throwable {
        if ("queryLocalInterface".equals(method.getName()) && args != null
                && args.length == 1 && BROKER_DESCRIPTOR.equals(args[0])) {
            IInterface local = getBrokerInterface(raw, (IBinder) proxyObj);
            if (local != null) {
                return local;
            }
        }
        if ("transact".equals(method.getName()) && args != null && args.length >= 4
                && args[0] instanceof Integer
                && ((Integer) args[0]).intValue() == TRANSACTION_GET_SERVICE
                && args[1] instanceof Parcel && args[2] instanceof Parcel
                && args[3] instanceof Integer) {
            Parcel data = (Parcel) args[1];
            Parcel reply = (Parcel) args[2];
            int flags = ((Integer) args[3]).intValue();
            int start = data.dataPosition();
            try {
                data.setDataPosition(0);
                data.enforceInterface(BROKER_DESCRIPTOR);
                IBinder callback = data.readStrongBinder();
                Parcelable request = null;
                if (data.readInt() != 0) {
                    Parcelable.Creator<?> creator = findServiceRequestCreator(classLoader());
                    if (creator == null) {
                        creator = findParcelableCreatorByMethod(classLoader());
                    }
                    if (creator != null) {
                        try {
                            Object value = creator.createFromParcel(data);
                            if (value instanceof Parcelable) {
                                request = (Parcelable) value;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (request != null) {
                    rewriteGuestPackage(request);
                    Parcel out = Parcel.obtain();
                    try {
                        out.writeInterfaceToken(BROKER_DESCRIPTOR);
                        out.writeStrongBinder(callback);
                        out.writeInt(1);
                        request.writeToParcel(out, 0);
                        out.setDataPosition(0);
                        return Boolean.valueOf(raw.transact(TRANSACTION_GET_SERVICE, out, reply, flags));
                    } finally {
                        out.recycle();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                try {
                    data.setDataPosition(start);
                } catch (Throwable ignored) {
                }
            }
        }
        try {
            return method.invoke(raw, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getTargetException();
            throw cause != null ? cause : e;
        }
    }

    /** Builds/caches the typed {@code IInterface} proxy for the GMS broker. */
    public static IInterface getBrokerInterface(final IBinder raw, final IBinder wrapper) {
        IInterface cached = BROKER_INTERFACES.get(raw);
        if (cached != null) {
            return cached;
        }
        try {
            final Class<?> brokerInterface = findGmsBrokerInterface(classLoader());
            if (brokerInterface == null) {
                return null;
            }
            IInterface proxy = (IInterface) Proxy.newProxyInstance(
                    brokerInterface.getClassLoader(), new Class<?>[]{brokerInterface},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args)
                                throws Throwable {
                            return invokeBroker(wrapper, raw, proxyObj, method, args);
                        }
                    });
            BROKER_INTERFACES.put(raw, proxy);
            return proxy;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeBroker(IBinder wrapper, IBinder raw, Object proxyObj,
                                       Method method, Object[] args) throws Throwable {
        if ("asBinder".equals(method.getName())) {
            return wrapper;
        }
        if (method.getDeclaringClass() == Object.class) {
            String name = method.getName();
            if ("toString".equals(name)) {
                return "GmsBrokerCompat";
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(args != null && args.length == 1 && proxyObj == args[0]);
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxyObj));
            }
            return null;
        }
        if (args != null && args.length == 2 && args[1] instanceof Parcelable
                && (args[0] == null || args[0] instanceof IInterface)) {
            for (Object arg : args) {
                if (arg == null) {
                    continue;
                }
                String argClass = arg.getClass().getName();
                if ("com.google.android.gms.common.internal.GetServiceRequest".equals(argClass)
                        || argClass.endsWith(".GetServiceRequest")
                        || arg instanceof Parcelable) {
                    rewriteGuestPackage(arg);
                }
            }
            IInterface callback = args[0] instanceof IInterface ? (IInterface) args[0] : null;
            Parcelable request = (Parcelable) args[1];
            Parcel out = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                out.writeInterfaceToken(BROKER_DESCRIPTOR);
                out.writeStrongBinder(callback == null ? null : callback.asBinder());
                out.writeInt(1);
                request.writeToParcel(out, 0);
                out.setDataPosition(0);
                if (raw.transact(TRANSACTION_GET_SERVICE, out, reply, 0)) {
                    reply.readException();
                    return null;
                }
                throw new RemoteException("Google Play services broker rejected getService");
            } finally {
                reply.recycle();
                out.recycle();
            }
        }
        throw new UnsupportedOperationException("Unsupported GMS broker call: " + method.getName());
    }

    /** Finds the hidden GMS broker AIDL interface using the guest class loader. */
    public static Class<?> findGmsBrokerInterface(ClassLoader loader) {
        try {
            Class<?> direct = Class.forName(BROKER_DESCRIPTOR, false, loader);
            if (isAidlInterface(direct)) {
                return direct;
            }
        } catch (Throwable ignored) {
        }
        try {
            HashSet<Class<?>> visited = new HashSet<>();
            Class<?> base = Class.forName("com.google.android.gms.common.internal.BaseGmsClient",
                    false, loader);
            for (Class<?> c = base; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    Class<?> found = findAidlInterface(method.getReturnType(), visited);
                    if (found != null) {
                        return found;
                    }
                    for (Class<?> parameter : method.getParameterTypes()) {
                        found = findAidlInterface(parameter, visited);
                        if (found != null) {
                            return found;
                        }
                    }
                }
                for (Field field : c.getDeclaredFields()) {
                    Class<?> found = findAidlInterface(field.getType(), visited);
                    if (found != null) {
                        return found;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Class<?> findAidlInterface(Class<?> type, HashSet<Class<?>> visited) {
        if (type == null || !visited.add(type)) {
            return null;
        }
        if (isAidlInterface(type)) {
            return type;
        }
        for (Class<?> iface : type.getInterfaces()) {
            Class<?> found = findAidlInterface(iface, visited);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static boolean isAidlInterface(Class<?> type) {
        if (type == null || !type.isInterface() || !IInterface.class.isAssignableFrom(type)) {
            return false;
        }
        for (Method method : type.getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 2 && IInterface.class.isAssignableFrom(params[0])
                    && Parcelable.class.isAssignableFrom(params[1])) {
                return true;
            }
        }
        return false;
    }

    private static Parcelable.Creator<?> findServiceRequestCreator(ClassLoader loader) {
        if (loader == null) {
            return null;
        }
        try {
            Class<?> request = Class.forName(
                    "com.google.android.gms.common.internal.GetServiceRequest", false, loader);
            Parcelable.Creator<?> creator = findCreator(request);
            if (creator != null) {
                return creator;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Parcelable.Creator<?> findParcelableCreatorByMethod(ClassLoader loader) {
        try {
            Class<?> broker = findGmsBrokerInterface(loader);
            if (broker == null) {
                return null;
            }
            for (Method method : broker.getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 2 && IInterface.class.isAssignableFrom(params[0])
                        && Parcelable.class.isAssignableFrom(params[1])) {
                    Parcelable.Creator<?> creator = findCreator(params[1]);
                    if (creator != null) {
                        return creator;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Parcelable.Creator<?> findCreator(Class<?> type) {
        if (type == null) {
            return null;
        }
        try {
            Object creator = type.getField("CREATOR").get(null);
            if (creator instanceof Parcelable.Creator) {
                return (Parcelable.Creator<?>) creator;
            }
        } catch (Throwable ignored) {
        }
        try {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        && Parcelable.Creator.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object creator = field.get(null);
                    if (creator instanceof Parcelable.Creator) {
                        return (Parcelable.Creator<?>) creator;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Guest -> host package identity rewriting
    // ---------------------------------------------------------------------

    public static void rewriteGuestPackage(Object obj) {
        String guest = PackageState.guestPackage;
        String host = PackageState.hostPackage;
        if (host == null || host.isEmpty() || guest == null || guest.isEmpty()
                || guest.equals(host) || obj == null) {
            return;
        }
        for (Class<?> type = obj.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value instanceof String && guest.equals(value)) {
                        field.set(obj, host);
                    } else if (value instanceof Bundle) {
                        rewriteBundle((Bundle) value, guest, host, 0);
                    } else if (value instanceof Intent) {
                        rewriteIntent((Intent) value, guest, host, 0);
                    } else if (value != null && "android.content.AttributionSource"
                            .equals(value.getClass().getName())) {
                        rewriteAttributionSourceFields(value);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void rewriteBundle(Bundle bundle, String guest, String host, int depth) {
        if (bundle == null || depth > 4) {
            return;
        }
        try {
            for (String key : bundle.keySet()) {
                Object value = bundle.get(key);
                if (value instanceof String && guest.equals(value)) {
                    bundle.putString(key, host);
                } else {
                    rewriteNested(value, guest, host, depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void rewriteIntent(Intent intent, String guest, String host, int depth) {
        if (intent == null || depth > 4) {
            return;
        }
        try {
            if (guest.equals(intent.getPackage())) {
                intent.setPackage(host);
            }
            Bundle extras = intent.getExtras();
            if (extras != null) {
                rewriteBundle(extras, guest, host, depth + 1);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void rewriteNested(Object obj, String guest, String host, int depth) {
        if (obj == null || depth > 4) {
            return;
        }
        try {
            if (obj instanceof Bundle) {
                rewriteBundle((Bundle) obj, guest, host, depth);
            } else if (obj instanceof Intent) {
                rewriteIntent((Intent) obj, guest, host, depth);
            } else if (obj instanceof Object[]) {
                Object[] array = (Object[]) obj;
                for (int i = 0; i < array.length; i++) {
                    Object value = array[i];
                    if (value instanceof String && guest.equals(value)) {
                        array[i] = host;
                    } else {
                        rewriteNested(value, guest, host, depth + 1);
                    }
                }
            } else if (obj instanceof ArrayList) {
                ArrayList<?> list = (ArrayList<?>) obj;
                @SuppressWarnings("unchecked")
                ArrayList<Object> mutable = (ArrayList<Object>) list;
                for (int i = 0; i < mutable.size(); i++) {
                    Object value = mutable.get(i);
                    if (value instanceof String && guest.equals(value)) {
                        mutable.set(i, host);
                    } else {
                        rewriteNested(value, guest, host, depth + 1);
                    }
                }
            } else if ("android.content.AttributionSource".equals(obj.getClass().getName())) {
                rewriteAttributionSourceFields(obj);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void rewriteAttributionSourceFields(Object source) {
        // First try the API 31+ AttributionSourceState layout; fall back to
        // direct fields for vendor/newer framework variants.
        PackageState.rewriteAttributionSource(source);
        try {
            Field uid = source.getClass().getDeclaredField("uid");
            uid.setAccessible(true);
            uid.setInt(source, Process.myUid());
        } catch (Throwable ignored) {
        }
        try {
            Field packageName = source.getClass().getDeclaredField("packageName");
            packageName.setAccessible(true);
            if (PackageState.hostPackage != null && !PackageState.hostPackage.isEmpty()) {
                packageName.set(source, PackageState.hostPackage);
            }
        } catch (Throwable ignored) {
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
