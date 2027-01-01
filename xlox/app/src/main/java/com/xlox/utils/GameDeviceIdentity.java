package com.xlox.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import net_62v.external.MetaCore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Presents the custom Android ID chosen in Settings to the game inside the
 * virtual container.
 *
 * <p>Installed from {@link com.xlox.BoxApplication}'s virtual-process
 * callbacks, exactly like {@link GameWebRouting}: early (before the loader
 * library loads) and again at SDK initialization. Uses only the Mundo public
 * chaining API — system-service calls are intercepted as they pass through
 * the container and only Android-ID reads are rewritten; everything else is
 * forwarded untouched.</p>
 *
 * <p>Fail-open by design: every step is guarded, an unavailable hook simply
 * leaves the game on the original ID, and the "applied" marker is written
 * only when a rewrite has really happened inside the game process.</p>
 */
public final class GameDeviceIdentity {

    private static final String TAG = "GameDeviceIdentity";
    private static final String ANDROID_ID = "android_id";

    /**
     * (service, method) pairs whose results can carry an Android ID read.
     * Registration is harmless when the SDK has no handler for a pair (the
     * registrar returns no previous handler and the candidate is skipped),
     * so the plausible content/settings/provider surface is offered once.
     */
    private static final String[][] CANDIDATES = {
            {"content", "call"},
            {"content", "query"},
            {"content", "callAsUser"},
            {"settings", "call"},
            {"settings", "query"},
            {"settings", "getString"},
            {"settings", "getStringForUser"},
            {"providers", "call"},
            {"providers", "query"},
    };

    private static boolean earlyTried;
    private static boolean finalTried;

    private GameDeviceIdentity() {
    }

    /** Early pass: runs before the loader library is loaded into the game. */
    public static synchronized void installEarly(Context context) {
        if (earlyTried) return;
        earlyTried = true;
        install(context);
    }

    /**
     * Final pass: repeats the early pass after SDK initialization, mirroring
     * web routing — if initializing the SDK replaced an early method table,
     * the final handlers chain onto whatever is current by then.
     */
    public static synchronized void installFinal(Context context) {
        if (finalTried) return;
        finalTried = true;
        install(context);
    }

    private static void install(Context context) {
        DeviceIdentity.Snapshot snapshot;
        try {
            snapshot = DeviceIdentity.snapshot(context);
        } catch (Throwable t) {
            Log.w(TAG, "Device identity state was unavailable");
            return;
        }
        if (!snapshot.hasCustom()) {
            DeviceIdentity.markCleared(context);
            return;
        }

        Context appContext = context.getApplicationContext();
        int chainedNow = 0;
        for (String[] candidate : CANDIDATES) {
            IdentityInterpreter handler = new IdentityInterpreter(
                    appContext, snapshot.currentId, snapshot.originalId);
            InvocationHandler previous;
            try {
                previous = MetaCore.addServiceInterpreter(candidate[0], candidate[1], handler);
            } catch (Throwable t) {
                previous = null;
            }
            if (previous != null) {
                handler.previous = previous;
                chainedNow++;
            }
        }
        if (chainedNow > 0) {
            Log.i(TAG, "Device identity handlers chained in this pass: " + chainedNow);
        } else {
            Log.w(TAG, "No device identity handler was available in the container SDK this pass; "
                    + "the game keeps the original ID until a later pass chains one");
        }
    }

    /**
     * Chains the SDK's existing handler, rewriting only recognised
     * Android-ID reads. The first real rewrite confirms the applied marker.
     */
    private static final class IdentityInterpreter implements InvocationHandler {
        private final Context context;
        private final String virtualId;
        private final String originalId;
        private InvocationHandler previous;
        private boolean confirmed;

        IdentityInterpreter(Context context, String virtualId, String originalId) {
            this.context = context;
            this.virtualId = virtualId;
            this.originalId = originalId;
        }

        @Override
        public Object invoke(Object base, Method method, Object[] arguments) throws Throwable {
            InvocationHandler delegate = previous;
            if (delegate == null) {
                // Registered but not chained yet (the registrar returned
                // before previous was assigned): fail open with an empty
                // result instead of throwing into the game's own call.
                Log.w(TAG, "Device identity handler invoked before chaining completed");
                return null;
            }
            Object result;
            try {
                result = delegate.invoke(base, method, arguments);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
            try {
                return rewrite(method, arguments, result);
            } catch (Throwable ignored) {
                // A rewrite problem must never break the game's own call.
                return result;
            }
        }

        private Object rewrite(Method method, Object[] arguments, Object result) {
            if (!looksLikeAndroidIdRead(method, arguments)) return result;
            if (result instanceof Bundle) {
                Bundle bundle = (Bundle) result;
                for (String key : new ArrayList<>(bundle.keySet())) {
                    Object value = bundle.get(key);
                    boolean isAndroidIdKey = ANDROID_ID.equals(key) || "value".equals(key);
                    boolean isOriginalValue = originalId != null && originalId.equals(value);
                    if (value instanceof String && (isAndroidIdKey || isOriginalValue)) {
                        bundle.putString(key, virtualId);
                    }
                }
                bundle.putString(ANDROID_ID, virtualId);
                bundle.putString("value", virtualId);
                confirmApplied();
                return bundle;
            }
            if (result instanceof String) {
                confirmApplied();
                return virtualId;
            }
            return result;
        }

        /**
         * Conservative shape check: an "android_id" name must be present and
         * the call must look like a settings read (GET_* method, settings
         * URI, or a getString-style service method). Anything else passes
         * through byte-for-byte.
         */
        private boolean looksLikeAndroidIdRead(Method method, Object[] arguments) {
            if (arguments == null || arguments.length == 0) return false;
            boolean hasName = false;
            boolean hasSettingsHint = method != null
                    && method.getName() != null
                    && method.getName().contains("getString");
            for (Object argument : arguments) {
                if (argument instanceof String) {
                    String text = (String) argument;
                    if (ANDROID_ID.equals(text)) hasName = true;
                    if (text.startsWith("GET_") || "secure".equals(text) || "settings".equals(text)) {
                        hasSettingsHint = true;
                    }
                } else if (argument instanceof Uri) {
                    Uri uri = (Uri) argument;
                    if ("settings".equals(uri.getAuthority())) hasSettingsHint = true;
                }
            }
            return hasName && hasSettingsHint;
        }

        private void confirmApplied() {
            if (confirmed) return;
            confirmed = true;
            DeviceIdentity.markApplied(context, virtualId);
            Log.i(TAG, "Custom Android ID presented inside the game");
        }
    }
}
