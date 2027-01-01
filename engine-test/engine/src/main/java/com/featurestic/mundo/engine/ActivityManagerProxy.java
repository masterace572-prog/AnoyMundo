// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.util.Log;

import com.featurestic.mundo.core.MundoEngine;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Proxy for {@code IActivityManager} / {@code IActivityTaskManager}.
 *
 * <p>It rewrites activity and service requests for the guest package so they
 * are handled by the host process, grants storage permissions, and wraps
 * content providers / GMS service connections so guest package identity never
 * leaks out of the sandbox.</p>
 */
public final class ActivityManagerProxy implements InvocationHandler {

    private static final String TAG = "MundoBinder";
    private final Object raw;

    // Per-method interpreter resolution cache. Binder proxies sit on hot
    // paths (permission checks, provider calls); resolving through four
    // registry lookups with fresh string concatenations on every call is
    // measurable churn on low-end devices. Entries are tagged with the
    // registry generation (see MundoEngine.addServiceInterpreter), so a
    // late registration still takes effect on the very next call.
    private static final class CachedInterpreter {
        final int generation;
        final InvocationHandler handler;

        CachedInterpreter(int generation, InvocationHandler handler) {
            this.generation = generation;
            this.handler = handler;
        }
    }

    private static final ConcurrentHashMap<Method, CachedInterpreter>
            sActivityInterpreterCache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Method, CachedInterpreter>
            sContentInterpreterCache = new ConcurrentHashMap<>();

    public ActivityManagerProxy(Object raw) {
        this.raw = raw;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        InvocationHandler interpreter = findInterpreter(method);
        if (interpreter != null) {
            return interpreter.invoke(raw, method, args);
        }
        return invokeDefault(raw, method, args);
    }

    private static InvocationHandler findInterpreter(Method method) {
        int generation = MundoEngine.getServiceInterpreterGeneration();
        CachedInterpreter cached = sActivityInterpreterCache.get(method);
        if (cached != null && cached.generation == generation) {
            return cached.handler;
        }
        String methodName = method.getName();
        InvocationHandler handler = MundoEngine.getServiceInterpreter("activity:" + methodName);
        if (handler == null) handler = MundoEngine.getServiceInterpreter("activity");
        if (handler == null) handler = MundoEngine.getServiceInterpreter("activity_task:" + methodName);
        if (handler == null) handler = MundoEngine.getServiceInterpreter("activity_task");
        cacheInterpreter(sActivityInterpreterCache, method, generation, handler);
        return handler;
    }

    private static InvocationHandler findContentInterpreter(Method method) {
        int generation = MundoEngine.getServiceInterpreterGeneration();
        CachedInterpreter cached = sContentInterpreterCache.get(method);
        if (cached != null && cached.generation == generation) {
            return cached.handler;
        }
        String methodName = method.getName();
        InvocationHandler handler = MundoEngine.getServiceInterpreter("content:" + methodName);
        if (handler == null) handler = MundoEngine.getServiceInterpreter("content");
        if (handler == null) handler = MundoEngine.getServiceInterpreter("settings:" + methodName);
        if (handler == null) handler = MundoEngine.getServiceInterpreter("settings");
        if (handler == null) handler = MundoEngine.getServiceInterpreter("providers:" + methodName);
        if (handler == null) handler = MundoEngine.getServiceInterpreter("providers");
        cacheInterpreter(sContentInterpreterCache, method, generation, handler);
        return handler;
    }

    private static void cacheInterpreter(
            ConcurrentHashMap<Method, CachedInterpreter> cache, Method method,
            int generation, InvocationHandler handler) {
        if (cache.size() > 4096) {
            cache.clear();
        }
        cache.put(method, new CachedInterpreter(generation, handler));
    }

    /** The proxy's own rewrite/dispatch logic, exposed so a chained SDK
     *  interpreter can forward into it (compiled-SDK chaining contract). */
    public static Object invokeDefault(Object raw, Method method, Object[] args) throws Throwable {
        String name = method.getName();

        if (args != null) {
            if ("startActivity".equals(name) || "startActivityAsUser".equals(name)) {
                rewriteStartActivityArgs(args);
            } else if ("startService".equals(name)) {
                Object handled = handleStartService(args);
                if (handled != null) {
                    return handled;
                }
            } else if ("stopService".equals(name)) {
                if (intentTargetsGuest(args)) {
                    return 0;
                }
            } else if ("bindService".equals(name) || "bindServiceInstance".equals(name)
                    || "bindIsolatedService".equals(name)) {
                boolean gms = false;
                for (Object arg : args) {
                    if (arg instanceof Intent) {
                        Intent intent = (Intent) arg;
                        String pkg = intent.getPackage();
                        if (pkg == null && intent.getComponent() != null) {
                            pkg = intent.getComponent().getPackageName();
                        }
                        String action = intent.getAction();
                        if (PackageState.isGuestPackage(pkg)) {
                            return 0;
                        }
                        if ("com.google.android.gms".equals(pkg)
                                || (action != null && action.startsWith("com.google.android.gms"))) {
                            gms = true;
                        }
                    }
                }
                if (gms) {
                    wrapGmsServiceConnectionArg(args);
                }
            } else if ("getIntentSender".equals(name)
                    || "getIntentSenderWithFeature".equals(name)
                    || "getIntentSenderWithSourceToken".equals(name)) {
                // PendingIntentController verifies that the caller uid owns
                // the package name passed to getIntentSender(). The guest
                // package is not installed for this uid, so use the host
                // package name while wrapping guest intents in our stubs.
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof String
                            && PackageState.isGuestPackage((String) args[i])) {
                        args[i] = PackageState.hostPackage;
                    }
                }
                wrapIntentSenderArray(args);
            } else {
                if (("checkPermission".equals(name) || "checkPermissionWithToken".equals(name)
                        || "checkUidPermission".equals(name))
                        && args.length > 0 && args[0] instanceof String) {
                    String permission = (String) args[0];
                    boolean guestSession = PackageState.guestPackage != null
                            && !PackageState.guestPackage.isEmpty();
                    // During a guest session every permission is granted
                    // (no system permission dialogs over the game); outside
                    // one, only the legacy storage grants apply.
                    if (guestSession
                            || "android.permission.READ_EXTERNAL_STORAGE".equals(permission)
                            || "android.permission.WRITE_EXTERNAL_STORAGE".equals(permission)) {
                        return 0; // PERMISSION_GRANTED
                    }
                }
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof String
                            && PackageState.isGuestPackage((String) args[i])) {
                        args[i] = PackageState.hostPackage;
                    }
                }
            }
        }

        try {
            Object result = method.invoke(raw, args);
            if (("getContentProvider".equals(name) || "getContentProviderExternal".equals(name))
                    && result != null) {
                wrapContentProvider(result);
            }
            return result;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw cause != null ? cause : e;
        }
    }

    private static void rewriteStartActivityArgs(Object[] args) {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof Intent) {
                Intent intent = (Intent) arg;
                ComponentName component = intent.getComponent();
                if (component != null
                        && PackageState.isGuestPackage(component.getPackageName())) {
                    int slot = Math.abs(PackageState.guestPackage.hashCode()) % 8;
                    Intent wrapper = new Intent();
                    wrapper.setClassName(PackageState.hostPackage,
                            "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
                    wrapper.putExtra("mundo_real_intent", intent);
                    wrapper.putExtra("mundo_target_pkg", PackageState.guestPackage);
                    wrapper.putExtra(MundoEngine.EXTRA_GUEST_LAUNCH, true);
                    args[i] = wrapper;
                }
            } else if (arg instanceof String
                    && PackageState.isGuestPackage((String) arg)) {
                args[i] = PackageState.hostPackage;
            }
        }
    }

    private static Object handleStartService(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Intent) {
                Intent intent = (Intent) arg;
                ComponentName component = intent.getComponent();
                String pkg = component != null ? component.getPackageName() : intent.getPackage();
                if (PackageState.isGuestPackage(pkg)) {
                    return component != null ? component
                            : new ComponentName(PackageState.guestPackage, "");
                }
            }
        }
        return null;
    }

    private static boolean intentTargetsGuest(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Intent) {
                Intent intent = (Intent) arg;
                ComponentName component = intent.getComponent();
                String pkg = component != null ? component.getPackageName() : intent.getPackage();
                if (PackageState.isGuestPackage(pkg)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void wrapIntentSenderArray(Object[] args) {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof Intent[]) {
                Intent[] intents = (Intent[]) arg;
                for (int j = 0; j < intents.length; j++) {
                    Intent intent = intents[j];
                    if (intent != null && intent.getComponent() != null
                            && PackageState.isGuestPackage(
                            intent.getComponent().getPackageName())) {
                        int slot = Math.abs(PackageState.guestPackage.hashCode()) % 8;
                        Intent wrapper = new Intent();
                        wrapper.setClassName(PackageState.hostPackage,
                                "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
                        wrapper.putExtra("mundo_real_intent", intent);
                        wrapper.putExtra("mundo_target_pkg", PackageState.guestPackage);
                        wrapper.putExtra(MundoEngine.EXTRA_GUEST_LAUNCH, true);
                        intents[j] = wrapper;
                    }
                }
            }
        }
    }

    private static void wrapGmsServiceConnectionArg(Object[] args) {
        try {
            Class<?> connClass = Class.forName("android.app.IServiceConnection");
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg != null && connClass.isInstance(arg)) {
                    args[i] = wrapServiceConnection(connClass, arg);
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "wrapGmsServiceConnectionArg failed", t);
        }
    }

    private static Object wrapServiceConnection(Class<?> connClass, final Object original)
            throws Exception {
        final IBinder[] localBinder = new IBinder[1];
        Object proxy = Proxy.newProxyInstance(connClass.getClassLoader(),
                new Class<?>[]{connClass}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxyObj, Method method, Object[] args)
                            throws Throwable {
                        if ("asBinder".equals(method.getName())) {
                            return localBinder[0];
                        }
                        if ("connected".equals(method.getName()) && args != null
                                && args.length >= 2 && args[1] instanceof IBinder) {
                            args[1] = GmsBinderCompat.wrapBinder((IBinder) args[1]);
                        }
                        try {
                            return method.invoke(original, args);
                        } catch (InvocationTargetException e) {
                            Throwable cause = e.getCause();
                            throw cause != null ? cause : e;
                        }
                    }
                });
        localBinder[0] = new GmsServiceConnectionProxy((IInterface) proxy, original);
        return proxy;
    }

    private static void wrapContentProvider(Object holder) {
        try {
            Field providerField = holder.getClass().getDeclaredField("provider");
            providerField.setAccessible(true);
            final Object provider = providerField.get(holder);
            if (provider == null || provider instanceof Proxy) {
                return;
            }
            Class<?> providerInterface = Class.forName("android.content.IContentProvider");
            if (!providerInterface.isInstance(provider)) {
                return;
            }
            Object proxy = Proxy.newProxyInstance(
                    providerInterface.getClassLoader(), new Class<?>[]{providerInterface},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args)
                                throws Throwable {
                            InvocationHandler interpreter = findContentInterpreter(method);
                            if (interpreter != null) {
                                return interpreter.invoke(provider, method, args);
                            }
                            return invokeProviderDefault(provider, method, args);
                        }
                    });
            providerField.set(holder, proxy);
        } catch (Throwable ignored) {
        }
    }

    /**
     * The content-provider proxy's own identity-rewrite path, exposed so a
     * chained SDK interpreter (e.g. an Android ID rewrite) forwards into it
     * instead of bypassing guest identity rewriting.
     */
    public static Object invokeProviderDefault(Object provider, Method method, Object[] args)
            throws Throwable {
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg instanceof String
                        && PackageState.isGuestPackage((String) arg)) {
                    args[i] = PackageState.hostPackage;
                } else if (arg != null && Build.VERSION.SDK_INT >= 31
                        && "android.content.AttributionSource"
                        .equals(arg.getClass().getName())) {
                    PackageState.patchAttributionSource(arg);
                }
            }
        }
        try {
            return method.invoke(provider, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw cause != null ? cause : e;
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
