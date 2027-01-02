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

/**
 * Same-UID Binder bridge allowing the loader's private login browser to deliver
 * OAuth callbacks directly from INSIDE the virtual game's own process.
 *
 * <p>Enforces consistent package, enabled, exported, and URI checks across
 * both guest and host queries, tracks foreground activity state across
 * pause/stop/destroy, and separates MIME type (null for untyped URIs) from
 * virtual user identity when calling {@link MetaPackageManager#queryIntentActivities}.</p>
 */
public final class GameWebCallbackBridge {
    private static final String TAG = "GameWebBridge";
    private static final String DESCRIPTOR = "com.xlox.GameWebCallbackBridge";
    public static final String EXTRA_BRIDGE = "com.xlox.extra.GUEST_CALLBACK_BRIDGE";
    private static final int TRANSACTION_DELIVER = IBinder.FIRST_CALL_TRANSACTION;
    private static final int TRANSACTION_GET_TASK_ID = IBinder.FIRST_CALL_TRANSACTION + 1;

    public static final int STATUS_UNAVAILABLE = 0;
    public static final int STATUS_ACTIVITY = 1;
    public static final int STATUS_APP = 2;
    public static final int STATUS_NO_HANDLER = 3;
    public static final int STATUS_FAILED = 4;
    public static final int STATUS_DIRECT_DELIVERED = 5;

    private static final Object LOCK = new Object();
    private static final long PENDING_BRIDGE_TTL_MS = 15L * 60L * 1000L;
    private static boolean lifecycleRegistered;
    private static volatile Application guestApplication;
    private static volatile WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> startedActivity = new WeakReference<>(null);
    private static final java.util.List<WeakReference<Activity>> aliveTaskActivities = new java.util.ArrayList<>();
    private static volatile IBinder bridgeBinder;
    private static volatile IBinder pendingHostBridge;
    private static volatile long pendingHostBridgeAtMs;
    private static volatile boolean externalReturnHandled;
    private static volatile long traceUntilMs;
    private static volatile int traceEventsLeft;

    private GameWebCallbackBridge() { }

    /**
     * Typed wrapper around {@link MetaPackageManager#queryIntentActivities(Intent, String, int)}.
     * The second String argument is a resolved MIME type (NOT a virtual user ID);
     * passing a non-null user ID causes IntentFilter.match to reject URI-only filters.
     */
    public static List<ResolveInfo> queryVirtualActivities(Intent probe, String resolvedMimeType, int flags) {
        return MetaPackageManager.queryIntentActivities(probe, resolvedMimeType, flags);
    }

    /** Consistent eligibility policy for externally sourced callback targets. */
    public static boolean isEligibleHandler(ActivityInfo info) {
        return info != null
                && GameLoginRouter.GAME.equals(info.packageName)
                && info.enabled
                && info.exported
                && info.name != null
                && !info.name.isEmpty();
    }

    /** Registers lifecycle tracking inside the virtual game process (idempotent). */
    public static boolean ensureInstalled() {
        synchronized (LOCK) {
            if (lifecycleRegistered && guestApplication != null) return true;
            Application app = resolveGuestApplication();
            if (app == null) return false;
            try {
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        if (isGameActivity(activity)) {
                            synchronized (LOCK) {
                                pruneDeadActivitiesLocked();
                                aliveTaskActivities.add(new WeakReference<>(activity));
                            }
                        }
                        traceLifecycle("cr", activity);
                    }

                    @Override
                    public void onActivityStarted(Activity activity) {
                        if (isGameActivity(activity)) {
                            startedActivity = new WeakReference<>(activity);
                        }
                    }

                    @Override
                    public void onActivityResumed(Activity activity) {
                        if (isGameActivity(activity)) {
                            resumedActivity = new WeakReference<>(activity);
                            startedActivity = new WeakReference<>(activity);
                        }
                        traceLifecycle("rs", activity);
                    }

                    @Override
                    public void onActivityPaused(Activity activity) {
                        clearIfMatch(resumedActivity, activity, true);
                    }

                    @Override
                    public void onActivityStopped(Activity activity) {
                        clearIfMatch(resumedActivity, activity, true);
                        clearIfMatch(startedActivity, activity, false);
                    }

                    @Override
                    public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        clearIfMatch(resumedActivity, activity, true);
                        clearIfMatch(startedActivity, activity, false);
                        if (activity != null) {
                            synchronized (LOCK) {
                                for (int i = aliveTaskActivities.size() - 1; i >= 0; i--) {
                                    Activity existing = aliveTaskActivities.get(i).get();
                                    if (existing == null || existing == activity) {
                                        aliveTaskActivities.remove(i);
                                    }
                                }
                            }
                        }
                    }
                });
                guestApplication = app;
                lifecycleRegistered = true;
                return true;
            } catch (RuntimeException ignored) {
                lifecycleRegistered = false;
                guestApplication = null;
                Log.w(TAG, "Guest lifecycle tracking unavailable");
                return false;
            }
        }
    }

    private static void pruneDeadActivitiesLocked() {
        for (int i = aliveTaskActivities.size() - 1; i >= 0; i--) {
            Activity a = aliveTaskActivities.get(i).get();
            if (a == null || a.isFinishing() || a.isDestroyed()) {
                aliveTaskActivities.remove(i);
            }
        }
    }

    private static Activity findAliveTaskActivity(String preferredSimpleName) {
        synchronized (LOCK) {
            pruneDeadActivitiesLocked();
            if (preferredSimpleName != null && !preferredSimpleName.isEmpty()) {
                for (int i = aliveTaskActivities.size() - 1; i >= 0; i--) {
                    Activity a = aliveTaskActivities.get(i).get();
                    if (a != null && preferredSimpleName.equals(a.getClass().getSimpleName())) {
                        return a;
                    }
                }
            }
            if (!aliveTaskActivities.isEmpty()) {
                return aliveTaskActivities.get(aliveTaskActivities.size() - 1).get();
            }
            return null;
        }
    }

    private static Activity findExactAliveActivity(String exactClassName) {
        if (exactClassName == null || exactClassName.isEmpty()) return null;
        synchronized (LOCK) {
            pruneDeadActivitiesLocked();
            for (int i = aliveTaskActivities.size() - 1; i >= 0; i--) {
                Activity a = aliveTaskActivities.get(i).get();
                if (a != null && exactClassName.equals(a.getClass().getName())) {
                    return a;
                }
            }
            return null;
        }
    }

    private static String aliveStackSummary() {
        StringBuilder sb = new StringBuilder();
        synchronized (LOCK) {
            pruneDeadActivitiesLocked();
            java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
            for (int i = aliveTaskActivities.size() - 1; i >= 0 && seen.size() < 4; i--) {
                Activity a = aliveTaskActivities.get(i).get();
                if (a != null) seen.add(a.getClass().getSimpleName());
            }
            for (String name : seen) {
                if (sb.length() + name.length() + 1 > 60) break;
                if (sb.length() > 0) sb.append(',');
                sb.append(name);
            }
        }
        return sb.toString();
    }

    private static void traceLifecycle(String kind, Activity activity) {
        if (activity == null || traceEventsLeft <= 0) return;
        if (System.currentTimeMillis() > traceUntilMs) {
            traceEventsLeft = 0;
            return;
        }
        traceEventsLeft--;
        GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                kind + ":" + activity.getClass().getSimpleName() + ":t=" + activity.getTaskId());
    }

    private static void clearIfMatch(WeakReference<Activity> ref, Activity target, boolean isResumed) {
        if (target != null && ref.get() == target) {
            if (isResumed) resumedActivity = new WeakReference<>(null);
            else startedActivity = new WeakReference<>(null);
        }
    }

    private static boolean isGameActivity(Activity activity) {
        return activity != null && GameLoginRouter.GAME.equals(activity.getPackageName());
    }

    /** Returns the same-UID Binder stub when running inside the virtual game process. */
    public static IBinder getBinder() {
        if (!ensureInstalled()) return null;
        IBinder existing = bridgeBinder;
        if (existing != null) return existing;
        synchronized (LOCK) {
            if (bridgeBinder == null) {
                bridgeBinder = new Stub();
            }
            return bridgeBinder;
        }
    }

    /** Host-side in-memory handoff so an external Custom Tab return can reach the live guest bridge. */
    public static void rememberPendingHostBridge(IBinder binder) {
        synchronized (LOCK) {
            externalReturnHandled = false;
            if (binder != null && binder.isBinderAlive()) {
                pendingHostBridge = binder;
                pendingHostBridgeAtMs = System.currentTimeMillis();
            } else {
                pendingHostBridge = null;
                pendingHostBridgeAtMs = 0L;
            }
        }
    }

    /** Returns the live pending guest bridge if still alive and within TTL; otherwise clears and returns null. */
    public static IBinder getPendingHostBridge() {
        synchronized (LOCK) {
            IBinder binder = pendingHostBridge;
            long at = pendingHostBridgeAtMs;
            if (binder == null || !binder.isBinderAlive()
                    || at <= 0L || (System.currentTimeMillis() - at) > PENDING_BRIDGE_TTL_MS) {
                pendingHostBridge = null;
                pendingHostBridgeAtMs = 0L;
                return null;
            }
            return binder;
        }
    }

    public static void clearPendingHostBridge() {
        synchronized (LOCK) {
            pendingHostBridge = null;
            pendingHostBridgeAtMs = 0L;
        }
    }

    public static void markExternalReturnHandled() {
        synchronized (LOCK) {
            pendingHostBridge = null;
            pendingHostBridgeAtMs = 0L;
            externalReturnHandled = true;
        }
    }

    public static boolean consumeExternalReturnHandled() {
        synchronized (LOCK) {
            boolean done = externalReturnHandled;
            externalReturnHandled = false;
            return done;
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

    /** Host-side IPC query returning the live virtual BGMI taskId, or -1 if unavailable. */
    public static int getGuestTaskId(IBinder binder) {
        if (binder == null) return -1;
        Parcel parcel = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            parcel.writeInterfaceToken(DESCRIPTOR);
            if (!binder.transact(TRANSACTION_GET_TASK_ID, parcel, reply, 0)) {
                return -1;
            }
            reply.readException();
            return reply.readInt();
        } catch (RemoteException | RuntimeException ignored) {
            return -1;
        } finally {
            reply.recycle();
            parcel.recycle();
        }
    }

    private static Application resolveGuestApplication() {
        Application cached = guestApplication;
        if (cached != null) return cached;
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

    private static Activity activeForegroundActivity() {
        Activity resumed = resumedActivity.get();
        if (resumed != null && !resumed.isFinishing() && !resumed.isDestroyed()) {
            return resumed;
        }
        Activity started = startedActivity.get();
        if (started != null && !started.isFinishing() && !started.isDestroyed()) {
            return started;
        }
        return null;
    }

    private static final class Stub extends Binder {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == TRANSACTION_GET_TASK_ID) {
                if (Binder.getCallingUid() != Process.myUid()) {
                    throw new SecurityException("Cross-UID query rejected");
                }
                data.enforceInterface(DESCRIPTOR);
                Activity act = activeForegroundActivity();
                if (act == null) act = findAliveTaskActivity("GameActivity");
                int tid = act != null ? act.getTaskId() : -1;
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeInt(tid);
                }
                return true;
            }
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
        Uri uri = Uri.parse(uriText);
        boolean isFb = "fbconnect".equalsIgnoreCase(uri.getScheme());
        Activity taskActivity = activeForegroundActivity();
        if (taskActivity == null) {
            taskActivity = findAliveTaskActivity(isFb ? "CustomTabMainActivity" : null);
        }
        boolean hasCtm = findExactAliveActivity("com.facebook.CustomTabMainActivity") != null;
        Application app = resolveGuestApplication();
        Context ctx = taskActivity != null ? taskActivity : app;
        if (ctx == null) return STATUS_UNAVAILABLE;

        ComponentName explicit = (compPkg != null && !compPkg.isEmpty() && compCls != null && !compCls.isEmpty())
                ? new ComponentName(compPkg, compCls) : null;
        ComponentName target = resolveInGuest(ctx, uri, explicit, requireMatchOnly);
        if (target == null) return STATUS_NO_HANDLER;

        String keys = GameWebPolicy.callbackKeyNames(uriText);
        String shortClass = target.getClassName();
        int dot = shortClass.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < shortClass.length()) shortClass = shortClass.substring(dot + 1);
        String ctxLabel = taskActivity != null ? taskActivity.getClass().getSimpleName() : "App";
        int ctxTid = taskActivity != null ? taskActivity.getTaskId() : -1;
        String stack = aliveStackSummary();
        traceUntilMs = System.currentTimeMillis() + 5000L;
        traceEventsLeft = 6;
        GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                "tgt:" + shortClass + ":ctx=" + ctxLabel + ":t=" + ctxTid + ":ctm=" + (hasCtm ? 1 : 0)
                        + (stack.isEmpty() ? "" : ":st=" + stack)
                        + (keys.isEmpty() ? "" : ":k=" + keys));

        // When the waiting CustomTabMainActivity is alive inside the virtual
        // game process, launching CustomTabActivity across Mundo's stub slots
        // creates an orphan duplicate CustomTabMainActivity with no caller.
        // Deliver the verified callback Intent straight to the waiting instance's
        // onNewIntent() so it returns RESULT_OK to its original parent Activity.
        if (isFb) {
            Activity ctm = findExactAliveActivity("com.facebook.CustomTabMainActivity");
            if (ctm != null && deliverToCustomTabMainActivity(ctm, uri, uriText)) {
                return STATUS_DIRECT_DELIVERED;
            }
        }

        Intent callback = new Intent(Intent.ACTION_VIEW, uri);
        callback.setPackage(GameLoginRouter.GAME);
        callback.setComponent(target);
        callback.addCategory(Intent.CATEGORY_DEFAULT);
        callback.addCategory(Intent.CATEGORY_BROWSABLE);
        copySafeExtras(extras, callback);

        // Same issue for single-activity Custom Tab handlers (e.g. ITOPCustomTabActivity):
        // launching the target across Mundo's stub slots creates a duplicate instance
        // instead of invoking onNewIntent() on the waiting Activity holding the auth state.
        if (!isFb) {
            Activity waiting = findExactAliveActivity(target.getClassName());
            if (waiting != null && deliverDirectOnNewIntent(waiting, callback)) {
                return STATUS_DIRECT_DELIVERED;
            }
        }
        if (taskActivity != null) {
            // Same-task launch: keeps the waiting CustomTabMainActivity / provider login
            // activity at the root of the task so onNewIntent() + RESULT_OK deliver instead
            // of spawning an orphaned duplicate Activity with no callingActivity.
            callback.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        } else {
            callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        try {
            ctx.startActivity(callback);
            Log.i(TAG, "Callback dispatched inside guest process");
            return taskActivity != null ? STATUS_ACTIVITY : STATUS_APP;
        } catch (RuntimeException e) {
            if (taskActivity != null && app != null) {
                try {
                    callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    app.startActivity(callback);
                    return STATUS_APP;
                } catch (RuntimeException fallbackErr) {
                    GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                            "ex:" + fallbackErr.getClass().getSimpleName());
                    return STATUS_FAILED;
                }
            }
            GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                    "ex:" + e.getClass().getSimpleName());
            Log.w(TAG, "Guest in-process callback launch failed");
            return STATUS_FAILED;
        }
    }

    private static boolean deliverDirectOnNewIntent(final Activity waiting, final Intent callback) {
        final boolean hasOnNewIntent = declaresOnNewIntent(waiting.getClass());
        final boolean[] delivered = {false};
        final boolean[] finished = {false};
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        waiting.runOnUiThread(() -> {
            try {
                if (waiting.isFinishing() || waiting.isDestroyed()) return;
                new android.app.Instrumentation().callActivityOnNewIntent(waiting, callback);
                delivered[0] = true;
                finished[0] = waiting.isFinishing();
            } catch (Throwable err) {
                GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                        "dniEx:" + err.getClass().getSimpleName());
                Log.w(TAG, "Direct onNewIntent delivery unavailable");
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                "dni=" + (delivered[0] ? 1 : 0) + ":oni=" + (hasOnNewIntent ? 1 : 0)
                        + ":fin=" + (finished[0] ? 1 : 0));
        return delivered[0];
    }

    private static boolean declaresOnNewIntent(Class<?> cls) {
        Class<?> cur = cls;
        while (cur != null && cur != Activity.class && cur != Object.class) {
            try {
                cur.getDeclaredMethod("onNewIntent", Intent.class);
                return true;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    private static boolean deliverToCustomTabMainActivity(final Activity ctm, final Uri uri, final String uriText) {
        final Class<?> ctmClass = ctm.getClass();
        final String refreshAction = readStaticString(ctmClass, "REFRESH_ACTION",
                "CustomTabMainActivity.action_refresh");
        final String extraUrlKey = readStaticString(ctmClass, "EXTRA_URL",
                "CustomTabMainActivity.extra_url");
        String redirectFallback = "CustomTabActivity.action_customTabRedirect";
        try {
            ClassLoader cl = ctmClass.getClassLoader();
            if (cl != null) {
                Class<?> ctClass = cl.loadClass("com.facebook.CustomTabActivity");
                redirectFallback = readStaticString(ctClass, "CUSTOM_TAB_REDIRECT_ACTION", redirectFallback);
            }
        } catch (Throwable ignored) {
            // Keep default constant string.
        }
        final String redirectAction = redirectFallback;

        final boolean[] accepted = {false};
        final String[] usedAction = {"none"};
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        ctm.runOnUiThread(() -> {
            try {
                if (ctm.isFinishing() || ctm.isDestroyed()) return;
                android.app.Instrumentation inst = new android.app.Instrumentation();
                String[] actions = new String[]{refreshAction, redirectAction};
                String[] tags = new String[]{"ref", "red"};
                for (int i = 0; i < actions.length; i++) {
                    Intent reply = new Intent(actions[i]);
                    reply.setPackage(GameLoginRouter.GAME);
                    reply.setComponent(new ComponentName(GameLoginRouter.GAME, ctmClass.getName()));
                    reply.setData(uri);
                    reply.putExtra(extraUrlKey, uriText);
                    inst.callActivityOnNewIntent(ctm, reply);
                    if (ctm.isFinishing()) {
                        accepted[0] = true;
                        usedAction[0] = tags[i];
                        break;
                    }
                }
            } catch (Throwable err) {
                GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                        "ctmEx:" + err.getClass().getSimpleName());
                Log.w(TAG, "Direct waiting-activity delivery unavailable");
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        GameWebTrace.append(net_62v.external.MetaCore.getHostContext(),
                "ctmFin=" + (accepted[0] ? 1 : 0) + ":act=" + usedAction[0]);
        return accepted[0];
    }

    private static String readStaticString(Class<?> cls, String fieldName, String fallback) {
        try {
            Object val = cls.getField(fieldName).get(null);
            if (val instanceof String && !((String) val).isEmpty()) return (String) val;
        } catch (Throwable ignored) {
            // Try Kotlin Companion below.
        }
        try {
            Object companion = cls.getField("Companion").get(null);
            if (companion != null) {
                Object val = companion.getClass().getField(fieldName).get(companion);
                if (val instanceof String && !((String) val).isEmpty()) return (String) val;
            }
        } catch (Throwable ignored) {
            // Fall back to standard SDK constant string.
        }
        return fallback;
    }

    private static ComponentName resolveInGuest(Context ctx, Uri uri, ComponentName explicit, boolean requireMatchOnly) {
        PackageManager pm = ctx.getPackageManager();
        if (explicit != null && GameLoginRouter.GAME.equals(explicit.getPackageName())) {
            try {
                ActivityInfo info = pm.getActivityInfo(explicit, 0);
                if (isEligibleHandler(info)) {
                    return explicit;
                }
            } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {
                // Fall through to intent resolution.
            }
            return null;
        }
        Intent[] probes = new Intent[]{
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
        };
        int[] flagOrder = new int[]{PackageManager.MATCH_DEFAULT_ONLY, 0};
        for (int flags : flagOrder) {
            for (Intent probe : probes) {
                try {
                    List<ResolveInfo> list = pm.queryIntentActivities(probe, flags);
                    ComponentName picked = pickEligibleActivity(list);
                    if (picked != null) return picked;
                } catch (RuntimeException ignored) {
                    // Try the next probe or virtual backend.
                }
            }
            for (Intent probe : probes) {
                try {
                    // Untyped URI: pass null MIME type (NOT GameLoginRouter.USER).
                    List<ResolveInfo> list = queryVirtualActivities(probe, null, flags);
                    ComponentName picked = pickEligibleActivity(list);
                    if (picked != null) return picked;
                } catch (RuntimeException ignored) {
                    // Try the next probe.
                }
            }
        }
        // Only fall back to bare resolveActivityInfo for non-HTTPS schemes;
        // HTTPS URLs must match a real declared App Link filter.
        if (!requireMatchOnly) {
            for (Intent probe : probes) {
                try {
                    ActivityInfo info = MetaPackageManager.resolveActivityInfo(probe);
                    if (isEligibleHandler(info)) {
                        return new ComponentName(info.packageName, info.name);
                    }
                } catch (RuntimeException ignored) {
                    // Continue.
                }
            }
        }
        return null;
    }

    private static ComponentName pickEligibleActivity(List<ResolveInfo> list) {
        if (list == null) return null;
        for (ResolveInfo resolve : list) {
            if (resolve == null) continue;
            ActivityInfo info = resolve.activityInfo;
            if (isEligibleHandler(info)) {
                return new ComponentName(info.packageName, info.name);
            }
        }
        return null;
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
