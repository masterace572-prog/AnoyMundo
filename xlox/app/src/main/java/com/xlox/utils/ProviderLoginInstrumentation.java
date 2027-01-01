package com.xlox.utils;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PersistableBundle;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Instrumentation-level intercept for provider sign-in starts.
 *
 * The container core may capture the real activity-manager service
 * before (or instead of) the singletons this loader can wrap, in
 * which case guest starts never reach the binder proxies. Every
 * start in the process still funnels through
 * Instrumentation.execStartActivity, so wrapping the installed
 * instrumentation as the outermost layer rewrites provider auth
 * entries to the contained loader WebView no matter who holds the
 * service afterwards. We always take the outermost slot: merely
 * sitting in a delegate field is not enough when the installed
 * outermost (guest SDK/core) starts activities through its
 * superclass instead of its field. The guard thread in
 * ProviderLoginBinderProxy restores the outermost slot within a
 * second whenever the core/SDK replaces it. All
 * other starts and lifecycle calls delegate untouched.
 *
 * execStartActivity is not declared here with @Override: recent
 * platform stubs no longer expose it (and older ones differ), so
 * the delegate method is located reflectively at install time and
 * probed for accessibility. If the platform refuses,
 * this layer simply does not install and the binder-proxy and
 * service-interpreter layers remain.
 */
public final class ProviderLoginInstrumentation extends Instrumentation {
    private static volatile Method execMethod;
    private static final AtomicInteger execs = new AtomicInteger();
    private final Instrumentation delegate;

    /** How often the framework dispatched execStartActivity to this layer. */
    public static int execCount() {
        return execs.get();
    }

    private ProviderLoginInstrumentation(Instrumentation delegate) {
        this.delegate = delegate;
    }

    /**
     * Installs the intercept once when the platform allows it.
     * Returns a short status word for diagnostics.
     */
    public static String installOnce() {
        try {
            // android.app.ActivityThread is absent from compile stubs on
            // recent platforms; reach it reflectively instead.
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Object thread = threadClass.getMethod("currentActivityThread").invoke(null);
            if (thread == null) return "failed";
            Field field = threadClass.getDeclaredField("mInstrumentation");
            field.setAccessible(true);
            Instrumentation current = (Instrumentation) field.get(thread);
            if (current == null) return "failed";
            if (current instanceof ProviderLoginInstrumentation) return "already";
            Method exec = findExecStartActivity(current.getClass());
            if (exec == null) return "failed";
            try {
                exec.setAccessible(true);
            } catch (RuntimeException ignored) {
                return "failed";
            }
            execMethod = exec;
            // Always become the outermost instrumentation. Presence in
            // a delegate field is not enough: the installed outermost
            // (guest SDK/core) may start activities through its
            // superclass instead of its delegate field, bypassing a
            // spliced layer entirely. Outermost placement guarantees
            // interception first; the guard thread in
            // ProviderLoginBinderProxy restores it within a second
            // whenever the core/SDK replaces it again.
            field.set(thread, new ProviderLoginInstrumentation(current));
            return "installed";
        } catch (Throwable ignored) {
            // Platform refused the swap; earlier layers still apply.
            return "failed";
        }
    }

    private static Method findExecStartActivity(Class<?> type) {
        Class<?> cursor = type;
        while (cursor != null) {
            try {
                return cursor.getDeclaredMethod("execStartActivity",
                        Context.class, IBinder.class, IBinder.class, Activity.class,
                        Intent.class, Integer.TYPE, Bundle.class);
            } catch (NoSuchMethodException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        return null;
    }

    // Not @Override: absent from current compile stubs, present
    // (hidden) in the framework classes this intercepts at runtime.
    @SuppressWarnings("unused")
    public Instrumentation.ActivityResult execStartActivity(Context who, IBinder contextThread,
            IBinder token, Activity activity, Intent intent, int requestCode, Bundle options) {
        execs.incrementAndGet();
        Intent resolved = ProviderLoginBinderProxy.redirectProviderLogin(intent);
        if (delegate == null || execMethod == null) return null;
        try {
            return (Instrumentation.ActivityResult) execMethod.invoke(delegate, who,
                    contextThread, token, activity, resolved, requestCode, options);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw new RuntimeException(cause);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Delegate unreachable reflectively; report not-delivered
            // instead of crashing the calling process.
            return null;
        }
    }

    @Override
    public Activity newActivity(Class<?> clazz, Context context, IBinder token,
            Application application, Intent intent, ActivityInfo info,
            CharSequence title, Activity parent, String activityName, Object token2) {
        try {
            if (delegate != null) {
                return delegate.newActivity(clazz, context, token, application, intent, info,
                        title, parent, activityName, token2);
            }
            return super.newActivity(clazz, context, token, application, intent, info,
                    title, parent, activityName, token2);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onCreate(Bundle arguments) {
        if (delegate != null) delegate.onCreate(arguments);
        else super.onCreate(arguments);
    }

    @Override
    public void onStart() {
        if (delegate != null) delegate.onStart();
        else super.onStart();
    }

    @Override
    public void callActivityOnCreate(Activity activity, Bundle icicle) {
        if (delegate != null) delegate.callActivityOnCreate(activity, icicle);
        else super.callActivityOnCreate(activity, icicle);
    }

    @Override
    public void callActivityOnCreate(Activity activity, Bundle icicle, PersistableBundle persistentState) {
        if (delegate != null) delegate.callActivityOnCreate(activity, icicle, persistentState);
        else super.callActivityOnCreate(activity, icicle, persistentState);
    }

    @Override
    public void callActivityOnDestroy(Activity activity) {
        if (delegate != null) delegate.callActivityOnDestroy(activity);
        else super.callActivityOnDestroy(activity);
    }

    @Override
    public void callActivityOnNewIntent(Activity activity, Intent intent) {
        if (delegate != null) delegate.callActivityOnNewIntent(activity, intent);
        else super.callActivityOnNewIntent(activity, intent);
    }

    @Override
    public void callActivityOnPause(Activity activity) {
        if (delegate != null) delegate.callActivityOnPause(activity);
        else super.callActivityOnPause(activity);
    }

    @Override
    public void callActivityOnPostCreate(Activity activity, Bundle icicle) {
        if (delegate != null) delegate.callActivityOnPostCreate(activity, icicle);
        else super.callActivityOnPostCreate(activity, icicle);
    }

    @Override
    public void callActivityOnPostCreate(Activity activity, Bundle icicle, PersistableBundle persistentState) {
        if (delegate != null) delegate.callActivityOnPostCreate(activity, icicle, persistentState);
        else super.callActivityOnPostCreate(activity, icicle, persistentState);
    }

    @Override
    public void callActivityOnRestart(Activity activity) {
        if (delegate != null) delegate.callActivityOnRestart(activity);
        else super.callActivityOnRestart(activity);
    }

    @Override
    public void callActivityOnRestoreInstanceState(Activity activity, Bundle savedInstanceState) {
        if (delegate != null) delegate.callActivityOnRestoreInstanceState(activity, savedInstanceState);
        else super.callActivityOnRestoreInstanceState(activity, savedInstanceState);
    }

    @Override
    public void callActivityOnRestoreInstanceState(Activity activity, Bundle savedInstanceState,
            PersistableBundle persistentState) {
        if (delegate != null) {
            delegate.callActivityOnRestoreInstanceState(activity, savedInstanceState, persistentState);
        } else {
            super.callActivityOnRestoreInstanceState(activity, savedInstanceState, persistentState);
        }
    }

    @Override
    public void callActivityOnResume(Activity activity) {
        if (delegate != null) delegate.callActivityOnResume(activity);
        else super.callActivityOnResume(activity);
    }

    @Override
    public void callActivityOnSaveInstanceState(Activity activity, Bundle outState) {
        if (delegate != null) delegate.callActivityOnSaveInstanceState(activity, outState);
        else super.callActivityOnSaveInstanceState(activity, outState);
    }

    @Override
    public void callActivityOnSaveInstanceState(Activity activity, Bundle outState,
            PersistableBundle outPersistentState) {
        if (delegate != null) {
            delegate.callActivityOnSaveInstanceState(activity, outState, outPersistentState);
        } else {
            super.callActivityOnSaveInstanceState(activity, outState, outPersistentState);
        }
    }

    @Override
    public void callActivityOnStart(Activity activity) {
        if (delegate != null) delegate.callActivityOnStart(activity);
        else super.callActivityOnStart(activity);
    }

    @Override
    public void callActivityOnStop(Activity activity) {
        if (delegate != null) delegate.callActivityOnStop(activity);
        else super.callActivityOnStop(activity);
    }
}
