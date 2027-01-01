package com.xlox.utils;

import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.IBinder;
import android.util.Log;

import com.xlox.BuildConfig;
import com.xlox.GameWebLoginActivity;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * In-process intercept for provider sign-in Custom Tabs.
 *
 * Facebook/X SDKs launch Custom Tabs locked to the resolved browser
 * package (for example com.android.chrome). Once such an intent
 * reaches the system it can only open that browser, which is the
 * reported "login opens in Chrome" failure, and neither chooser
 * priority nor manifest filters can preempt a package-locked intent.
 * Every activity start in this process funnels through the activity
 * manager, so wrapping its singletons lets the loader rewrite
 * provider auth entries to its own contained WebView before any
 * browser is involved. Modern Android routes starts through
 * IActivityTaskManager ("activity_task"), older paths through
 * IActivityManager ("activity"), so both are wrapped, plus the
 * ServiceManager binder cache for uncached lookups. All other calls
 * delegate untouched, preserving the container core's own handling
 * (its stub swap for guest activities still runs in the delegate).
 * The swap is fully reflective, so it does not depend on hidden-API
 * signatures staying stable across platform versions. Installs are
 * idempotent and silent on failure; the service-interpreter hook
 * and manifest catcher remain as earlier layers.
 */
public final class ProviderLoginBinderProxy {
    private static final String TAG = "ProviderLogin";

    private ProviderLoginBinderProxy() { }

    /** Wraps both activity-manager services; safe to call repeatedly. */
    public static void installOnce() {
        wrapService("activity", "android.app.IActivityManager",
                "android.app.ActivityManagerNative");
        wrapService("activity_task", "android.app.IActivityTaskManager",
                "android.app.ActivityTaskManager");
    }

    private static void wrapService(String service, String ifaceName, String holderName) {
        try {
            Class<?> iface = Class.forName(ifaceName);
            wrapSingletons(holderName, iface);
            swapBinderCache(service, ifaceName, iface);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The platform refused this layer; the others still apply.
        }
    }

    /** Wraps every static Singleton in the holder whose service is this interface. */
    private static void wrapSingletons(String holderName, Class<?> iface) {
        Class<?> holder;
        try {
            holder = Class.forName(holderName);
        } catch (ReflectiveOperationException ignored) {
            return;
        }
        ClassLoader loader = iface.getClassLoader();
        for (Field field : holder.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !"android.util.Singleton".equals(field.getType().getName())) continue;
            try {
                field.setAccessible(true);
                Object singleton = field.get(null);
                if (singleton == null) continue;
                Method get = singleton.getClass().getMethod("get");
                Object current = get.invoke(singleton);
                if (current == null || !iface.isInstance(current) || isOurs(current)) continue;
                Object proxy = Proxy.newProxyInstance(loader,
                        new Class<?>[] { iface }, new Handler(current));
                Field instanceField = findField(singleton.getClass(), "mInstance");
                instanceField.setAccessible(true);
                instanceField.set(singleton, proxy);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate field.
            }
        }
    }

    /**
     * Replaces the cached binder so future uncached service lookups
     * resolve to our interface proxy via queryLocalInterface.
     */
    private static void swapBinderCache(String service, String ifaceName, Class<?> iface)
            throws ReflectiveOperationException {
        Class<?> serviceManager = Class.forName("android.os.ServiceManager");
        Method getService = serviceManager.getMethod("getService", String.class);
        Object realBinder = getService.invoke(null, service);
        if (!(realBinder instanceof IBinder) || isOursBinder(realBinder)) return;
        Class<?> stub = Class.forName(ifaceName + "$Stub");
        Method asInterface = stub.getMethod("asInterface", IBinder.class);
        Object realIface = asInterface.invoke(null, realBinder);
        if (realIface == null || !iface.isInstance(realIface)) return;
        ClassLoader loader = iface.getClassLoader();
        Object ifaceProxy = Proxy.newProxyInstance(loader,
                new Class<?>[] { iface }, new Handler(realIface));
        Object binderProxy = Proxy.newProxyInstance(loader,
                new Class<?>[] { IBinder.class },
                new BinderHandler((IBinder) realBinder, ifaceProxy, ifaceName));
        for (Field field : serviceManager.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !Map.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
                Object cache = field.get(null);
                if (cache instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, IBinder> map = (Map<String, IBinder>) cache;
                    map.put(service, (IBinder) binderProxy);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate cache field.
            }
        }
    }

    private static boolean isOurs(Object current) {
        return Proxy.isProxyClass(current.getClass())
                && Proxy.getInvocationHandler(current) instanceof Handler;
    }

    private static boolean isOursBinder(Object binder) {
        return Proxy.isProxyClass(binder.getClass())
                && Proxy.getInvocationHandler(binder) instanceof BinderHandler;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> cursor = type;
        while (cursor != null) {
            try {
                return cursor.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Provider auth entries become contained loader WebView starts.
     * Guest-targeted intents (explicit game component or package) and
     * every non-auth intent pass through unchanged.
     */
    private static Intent redirectProviderLogin(Intent intent) {
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return intent;
        ComponentName component = intent.getComponent();
        if (component != null && GameLoginRouter.GAME.equals(component.getPackageName())) return intent;
        if (GameLoginRouter.GAME.equals(intent.getPackage())) return intent;
        Uri uri = intent.getData();
        if (uri == null || !GameWebPolicy.isAuthenticationEntry(uri.toString())) return intent;
        Intent contained = new Intent();
        contained.setComponent(new ComponentName(BuildConfig.APPLICATION_ID,
                GameWebLoginActivity.class.getName()));
        contained.setAction(GameWebPolicy.ACTION);
        contained.setData(uri);
        contained.setFlags(intent.getFlags() | Intent.FLAG_ACTIVITY_NEW_TASK);
        return contained;
    }

    private static final class Handler implements InvocationHandler {
        private final Object delegate;

        Handler(Object delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object[] forwarded = args;
            if (args != null && method.getName().startsWith("startActivity")) {
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof Intent) {
                        Intent resolved = redirectProviderLogin((Intent) args[i]);
                        if (resolved != args[i]) {
                            forwarded = args.clone();
                            forwarded[i] = resolved;
                            Log.i(TAG, "Sign-in page kept inside the loader");
                        }
                        break;
                    }
                }
            }
            try {
                return method.invoke(delegate, forwarded);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    /** Binder proxy whose local interface is our service proxy. */
    private static final class BinderHandler implements InvocationHandler {
        private final IBinder delegate;
        private final Object localInterface;
        private final String descriptor;

        BinderHandler(IBinder delegate, Object localInterface, String descriptor) {
            this.delegate = delegate;
            this.localInterface = localInterface;
            this.descriptor = descriptor;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("queryLocalInterface".equals(method.getName()) && args != null
                    && args.length == 1 && descriptor.equals(args[0])) {
                return localInterface;
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }
}
