package com.xlox.utils;

import android.app.Activity;
import android.app.ActivityThread;
import android.app.Application;
import android.app.Instrumentation;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PersistableBundle;
import android.view.WindowManager;

import com.xlox.BuildConfig;
import com.xlox.GameWebLoginActivity;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

/**
 * Outermost in-process intercept for provider sign-in pages.
 *
 * Facebook/X SDKs launch Custom Tabs locked to the resolved browser
 * package (for example com.android.chrome). Once such an intent
 * reaches the system it can only open that browser, which is the
 * reported "login opens in Chrome" failure, and neither chooser
 * priority nor manifest filters can preempt a package-locked intent.
 * Every activity start in this process funnels through
 * Instrumentation.execStartActivity, so wrapping the installed
 * instrumentation lets the loader rewrite provider auth entries to
 * its own contained WebView before any browser is involved. All
 * other starts and lifecycle calls delegate untouched, preserving
 * the container core's own instrumentation behavior (its stub swap
 * for guest activities still runs in the delegate). Installs are
 * idempotent and silent on failure; the service-interpreter hook
 * and manifest catcher remain as earlier layers.
 */
public final class ProviderLoginInstrumentation extends Instrumentation {
    private final Instrumentation delegate;

    private ProviderLoginInstrumentation(Instrumentation delegate) {
        this.delegate = delegate;
    }

    /** Wraps the process instrumentation once; safe to call repeatedly. */
    public static void installOnce() {
        ActivityThread thread = ActivityThread.currentActivityThread();
        if (thread == null) return;
        try {
            Field field = ActivityThread.class.getDeclaredField("mInstrumentation");
            field.setAccessible(true);
            Instrumentation current = (Instrumentation) field.get(thread);
            if (current == null || current instanceof ProviderLoginInstrumentation) return;
            field.set(thread, new ProviderLoginInstrumentation(current));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The platform refused the swap; earlier routing layers still apply.
        }
    }

    @Override
    public ActivityResult execStartActivity(Context who, IBinder contextThread, IBinder token,
            Activity activity, Intent intent, int requestCode, Bundle options) {
        Intent resolved = redirectProviderLogin(intent);
        if (delegate != null) {
            return delegate.execStartActivity(who, contextThread, token, activity, resolved,
                    requestCode, options);
        }
        return super.execStartActivity(who, contextThread, token, activity, resolved,
                requestCode, options);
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

    @Override
    public Activity newActivity(Class<?> clazz, Context context, IBinder token,
            Application application, Intent intent, ActivityInfo info,
            CharSequence title, Activity parent)
            throws InstantiationException, IllegalAccessException, InvocationTargetException {
        if (delegate != null) {
            return delegate.newActivity(clazz, context, token, application, intent, info, title, parent);
        }
        return super.newActivity(clazz, context, token, application, intent, info, title, parent);
    }

    @Override
    public Application newApplication(Class<? extends Application> clazz, Context context)
            throws InstantiationException, IllegalAccessException, InvocationTargetException {
        if (delegate != null) return delegate.newApplication(clazz, context);
        return super.newApplication(clazz, context);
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
    public Bundle callActivityOnSaveInstanceState(Activity activity, Bundle outState) {
        if (delegate != null) return delegate.callActivityOnSaveInstanceState(activity, outState);
        return super.callActivityOnSaveInstanceState(activity, outState);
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

    @Override
    public void callActivityOnUserLeaveHint(Activity activity) {
        if (delegate != null) delegate.callActivityOnUserLeaveHint(activity);
        else super.callActivityOnUserLeaveHint(activity);
    }

    @Override
    public void callActivityOnWindowAttributesChanged(Activity activity,
            WindowManager.LayoutParams attrs) {
        if (delegate != null) delegate.callActivityOnWindowAttributesChanged(activity, attrs);
        else super.callActivityOnWindowAttributesChanged(activity, attrs);
    }
}
