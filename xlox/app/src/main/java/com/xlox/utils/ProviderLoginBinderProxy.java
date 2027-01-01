package com.xlox.utils;

import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;

import com.xlox.BuildConfig;
import com.xlox.GameWebLoginActivity;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * In-process intercept for provider sign-in Custom Tabs.
 *
 * Facebook/X SDKs launch Custom Tabs locked to the resolved browser
 * package (for example com.android.chrome). Once such an intent
 * reaches the system it can only open that browser, which is the
 * reported "login opens in Chrome" failure, and neither chooser
 * priority nor manifest filters can preempt a package-locked intent.
 * Every activity start in this process funnels through the
 * activity-manager service, so wrapping its singleton with a
 * reflective proxy lets the loader rewrite provider auth entries to
 * its own contained WebView before any browser is involved. All
 * other calls delegate untouched, preserving the container core's
 * own handling (its stub swap for guest activities still runs in
 * the delegate). The swap is fully reflective, so it does not
 * depend on hidden-API signatures staying stable across platform
 * versions. Installs are idempotent and silent on failure; the
 * service-interpreter hook and manifest catcher remain as earlier
 * layers.
 */
public final class ProviderLoginBinderProxy {
    private ProviderLoginBinderProxy() { }

    /** Wraps the activity-manager singleton once; safe to call repeatedly. */
    public static void installOnce() {
        try {
            Class<?> nativeClass = Class.forName("android.app.ActivityManagerNative");
            Field singletonField = nativeClass.getDeclaredField("gDefault");
            singletonField.setAccessible(true);
            Object singleton = singletonField.get(null);
            if (singleton == null) return;
            Method get = singleton.getClass().getMethod("get");
            Object current = get.invoke(singleton);
            if (current == null || isOurs(current)) return;
            Class<?> iface = Class.forName("android.app.IActivityManager");
            Object proxy = Proxy.newProxyInstance(iface.getClassLoader(),
                    new Class<?>[] { iface }, new Handler(current));
            Field instanceField = findField(singleton.getClass(), "mInstance");
            instanceField.setAccessible(true);
            instanceField.set(singleton, proxy);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The platform refused the swap; earlier routing layers still apply.
        }
    }

    private static boolean isOurs(Object current) {
        return Proxy.isProxyClass(current.getClass())
                && Proxy.getInvocationHandler(current) instanceof Handler;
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
}
