package com.xlox.utils;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;

import net_62v.external.MetaPackageManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Same-UID Binder bridge allowing the loader's private login browser to deliver
 * OAuth callbacks directly from INSIDE the virtual game's own process.
 *
 * <p>Calling {@code startActivity} from the virtual game's process keeps the
 * callback inside the container's own task/process boundary instead of crossing
 * host-to-virtual through {@code MundoIntermediary}. Only URIs permitted by
 * {@link GameWebPolicy#mayBeCallback(String)} targeting {@link GameLoginRouter#GAME}
 * are ever dispatched, and no URL/token values are logged.</p>
 */
public final class GameWebCallbackBridge {
    private static final String TAG = "GameWebBridge";
    private static final String DESCRIPTOR = "com.xlox.GameWebCallbackBridge";
    public static final String EXTRA_BRIDGE = "com.xlox.extra.GUEST_CALLBACK_BRIDGE";
    private static final int TRANSACTION_DELIVER = IBinder.FIRST_CALL_TRANSACTION;

    public static final int STATUS_UNAVAILABLE = 0;
    public static final int STATUS_ACTIVITY = 1;
    public static final int STATUS_APP = 2;
    public static final int STATUS_NO_HANDLER = 3;
    public static final int STATUS_FAILED = 4;

    private static final AtomicBoolean installed = new AtomicBoolean(false);
    private static volatile Application guestApplication;
    private static volatile WeakReference<Activity> topGameActivity = new WeakReference<>(null);
    private static volatile IBinder bridgeBinder;

    private GameWebCallbackBridge() { }

    /** Registers lifecycle tracking inside the virtual game process (idempotent). */
    public static void ensureInstalled() {
        Application app = resolveGuestApplication();
        if (app == null) return;
        guestApplication = app;
        if (installed.compareAndSet(false, true)) {
            try {
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        remember(activity);
                    }

                    @Override
                    public void onActivityStarted(Activity activity) {
                        remember(activity);
                    }

                    @Override
                    public void onActivityResumed(Activity activity) {
                        remember(activity);
                    }

                    @Override
                    public void onActivityPaused(Activity activity) { }

                    @Override
                    public void onActivityStopped(Activity activity) { }

                    @Override
                    public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        Activity current = topGameActivity.get();
                        if (current == activity) topGameActivity = new WeakReference<>(null);
                    }
                });
            } catch (RuntimeException ignored) {
                installed.set(false);
                Log.w(TAG, "Guest lifecycle tracking unavailable");
            }
        }
    }

    /** Returns the same-UID Binder stub when running inside the virtual game process. */
    public static IBinder getBinder() {
        ensureInstalled();
        if (guestApplication == null) return null;
        IBinder existing = bridgeBinder;
        if (existing != null) return existing;
        synchronized (GameWebCallbackBridge.class) {
            if (bridgeBinder == null) {
                bridgeBinder = new Stub();
            }
            return bridgeBinder;
        }
    }

    /** Host-side IPC call into the virtual game's live process. */
    public static int deliver(IBinder binder, Uri callbackUri, ComponentName component,
                              Bundle primitiveExtras, boolean requireMatchOnly) {
        if (binder == null || callbackUri == null) return STATUS_UNAVAILABLE;
        Parcel parcel = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            parcel.writeInterfaceToken(DESCRIPTOR);
            parcel.writeString(callbackUri.toString());
            parcel.writeString(component == null ? "" : component.getPackageName());
            parcel.writeString(component == null ? "" : component.getClassName());
            parcel.writeBundle(primitiveExtras);
            parcel.writeInt(requireMatchOnly ? 1 : 0);
            if (!binder.transact(TRANSACTION_DELIVER, parcel, reply, 0)) {
                return STATUS_UNAVAILABLE;
            }
            reply.readException();
            return reply.readInt();
        } catch (RemoteException | RuntimeException ignored) {
            Log.w(TAG, "Guest callback bridge unreachable");
            return STATUS_UNAVAILABLE;
        } finally {
            reply.recycle();
            parcel.recycle();
        }
    }

    private static void remember(Activity activity) {
        if (activity == null) return;
        String pkg = activity.getPackageName();
        if (GameLoginRouter.GAME.equals(pkg)) {
            topGameActivity = new WeakReference<>(activity);
        }
    }

    private static Application resolveGuestApplication() {
        if (guestApplication != null) return guestApplication;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method current = at.getMethod("currentApplication");
            Object obj = current.invoke(null);
            if (obj instanceof Application) {
                Application app = (Application) obj;
                if (GameLoginRouter.GAME.equals(app.getPackageName())) {
                    return app;
                }
            }
        } catch (Throwable ignored) {
            // Unavailable on non-game processes or unusual ROM stubs.
        }
        return null;
    }

    private static final class Stub extends Binder {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != TRANSACTION_DELIVER) {
                return super.onTransact(code, data, reply, flags);
            }
            if (Binder.getCallingUid() != Process.myUid()) {
                throw new SecurityException("Cross-UID callback rejected");
            }
            data.enforceInterface(DESCRIPTOR);
            String uriText = data.readString();
            String compPkg = data.readString();
            String compCls = data.readString();
            Bundle extras = data.readBundle(Stub.class.getClassLoader());
            boolean requireMatchOnly = data.readInt() != 0;

            int status = dispatchInGuest(uriText, compPkg, compCls, extras, requireMatchOnly);
            if (reply != null) {
                reply.writeNoException();
                reply.writeInt(status);
            }
            return true;
        }
    }

    private static int dispatchInGuest(String uriText, String compPkg, String compCls,
                                       Bundle extras, boolean requireMatchOnly) {
        if (uriText == null || !GameWebPolicy.mayBeCallback(uriText)) return STATUS_NO_HANDLER;
        if (compPkg != null && !compPkg.isEmpty() && !GameLoginRouter.GAME.equals(compPkg)) {
            return STATUS_NO_HANDLER;
        }
        Activity activity = topGameActivity.get();
        Application app = resolveGuestApplication();
        Context ctx = (activity != null && !activity.isFinishing() && !activity.isDestroyed()) ? activity : app;
        if (ctx == null) return STATUS_UNAVAILABLE;

        Uri uri = Uri.parse(uriText);
        ComponentName explicit = (compPkg != null && !compPkg.isEmpty() && compCls != null && !compCls.isEmpty())
                ? new ComponentName(compPkg, compCls) : null;
        ComponentName target = resolveInGuest(ctx, uri, explicit, requireMatchOnly);
        if (target == null) return STATUS_NO_HANDLER;

        Intent callback = new Intent(Intent.ACTION_VIEW, uri);
        callback.setPackage(GameLoginRouter.GAME);
        callback.setComponent(target);
        callback.addCategory(Intent.CATEGORY_DEFAULT);
        callback.addCategory(Intent.CATEGORY_BROWSABLE);
        copySafeExtras(extras, callback);
        callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            ctx.startActivity(callback);
            Log.i(TAG, "Callback launched inside guest process");
            return ctx == activity ? STATUS_ACTIVITY : STATUS_APP;
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Guest in-process callback launch failed");
            return STATUS_FAILED;
        }
    }

    private static ComponentName resolveInGuest(Context ctx, Uri uri, ComponentName explicit, boolean requireMatchOnly) {
        PackageManager pm = ctx.getPackageManager();
        if (explicit != null && GameLoginRouter.GAME.equals(explicit.getPackageName())) {
            try {
                ActivityInfo info = pm.getActivityInfo(explicit, 0);
                if (info != null && info.enabled && GameLoginRouter.GAME.equals(info.packageName)) {
                    return explicit;
                }
            } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {
                // Fall through to intent resolution.
            }
        }
        Intent[] probes = new Intent[]{
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
        };
        for (Intent probe : probes) {
            try {
                List<ResolveInfo> list = pm.queryIntentActivities(probe, 0);
                ComponentName picked = pickGameActivity(list);
                if (picked != null) return picked;
            } catch (RuntimeException ignored) {
                // Try the next probe or MetaPackageManager.
            }
        }
        for (Intent probe : probes) {
            try {
                List<ResolveInfo> list = MetaPackageManager.queryIntentActivities(probe, GameLoginRouter.USER, 0);
                ComponentName picked = pickGameActivity(list);
                if (picked != null) return picked;
            } catch (RuntimeException ignored) {
                // Try the next probe.
            }
        }
        // Only fall back to bare resolveActivityInfo for non-HTTPS schemes;
        // HTTPS URLs must match a real declared App Link filter.
        if (!requireMatchOnly) {
            for (Intent probe : probes) {
                try {
                    ActivityInfo info = MetaPackageManager.resolveActivityInfo(probe);
                    if (info != null && GameLoginRouter.GAME.equals(info.packageName)
                            && info.enabled && info.name != null) {
                        return new ComponentName(info.packageName, info.name);
                    }
                } catch (RuntimeException ignored) {
                    // Continue.
                }
            }
        }
        return null;
    }

    private static ComponentName pickGameActivity(List<ResolveInfo> list) {
        if (list == null) return null;
        ActivityInfo fallback = null;
        for (ResolveInfo resolve : list) {
            if (resolve == null || resolve.activityInfo == null) continue;
            ActivityInfo info = resolve.activityInfo;
            if (!GameLoginRouter.GAME.equals(info.packageName) || !info.enabled || info.name == null) continue;
            if (info.exported) {
                return new ComponentName(info.packageName, info.name);
            }
            if (fallback == null) fallback = info;
        }
        return fallback == null ? null : new ComponentName(fallback.packageName, fallback.name);
    }

    private static void copySafeExtras(Bundle source, Intent target) {
        if (source == null) return;
        for (String key : source.keySet()) {
            if (key == null || key.startsWith("android.") || key.startsWith("androidx.")
                    || "browser_fallback_url".equals(key)) continue;
            Object obj = source.get(key);
            if (obj instanceof String) target.putExtra(key, (String) obj);
            else if (obj instanceof Boolean) target.putExtra(key, ((Boolean) obj).booleanValue());
            else if (obj instanceof Integer) target.putExtra(key, ((Integer) obj).intValue());
            else if (obj instanceof Long) target.putExtra(key, ((Long) obj).longValue());
        }
    }
}
