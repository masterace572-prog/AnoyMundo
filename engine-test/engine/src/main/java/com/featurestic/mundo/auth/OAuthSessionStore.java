// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Short-lived state for Facebook browser OAuth callbacks.
 *
 * <p>The bridge registers the expected redirect when a login starts. The
 * exported callback activity claims the matching callback and completes the
 * session; the still-alive bridge then dispatches it into the guest. The
 * pending session is also mirrored to SharedPreferences so the callback
 * still validates if the process was restarted while the browser was open
 * (bounded by the same 15-minute TTL).</p>
 */
public final class OAuthSessionStore {
    private static final Object LOCK = new Object();
    private static final long SESSION_TTL_MS = 15L * 60L * 1000L;
    private static final long COMPLETED_TTL_MS = 15_000L;
    private static final int MAX_SESSIONS = 6;

    private static final String PREFS_NAME = "mundo_oauth_sessions";
    private static final String KEY_AUTH_URI = "auth_uri";
    private static final String KEY_REDIRECT_URI = "redirect_uri";
    private static final String KEY_PACKAGE = "pkg";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_STARTED_WALL_MS = "started_wall_ms";

    private static final List<Session> SESSIONS = new ArrayList<>();
    private static long nextGeneration = 1L;
    private static volatile Runnable sCompletionListener;
    private static volatile Context sAppContext;

    private OAuthSessionStore() {
    }

    public static void attachContext(Context context) {
        if (context != null) {
            sAppContext = context.getApplicationContext();
        }
    }

    public static void setCompletionListener(Runnable listener) {
        sCompletionListener = listener;
    }

    public static boolean hasCompletionListener() {
        return sCompletionListener != null;
    }

    public static long begin(Uri authUri, Uri expectedRedirectUri,
                             String virtualPackage, int userId) {
        if (authUri == null || expectedRedirectUri == null
                || virtualPackage == null || virtualPackage.trim().isEmpty() || userId < 0) {
            return -1L;
        }
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            purgeLocked(now);
            removeTargetLocked(virtualPackage, userId);
            while (SESSIONS.size() >= MAX_SESSIONS) {
                SESSIONS.remove(0);
            }
            long generation = nextGeneration++;
            if (nextGeneration <= 0L) {
                nextGeneration = 1L;
            }
            SESSIONS.add(new Session(
                    generation,
                    authUri,
                    expectedRedirectUri,
                    virtualPackage,
                    userId,
                    now));
            persistLocked(authUri, expectedRedirectUri, virtualPackage, userId);
            return generation;
        }
    }

    public static Claim claim(Uri callbackUri) {
        if (callbackUri == null) {
            return null;
        }
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            purgeLocked(now);

            Session matched = findMatchLocked(callbackUri);
            if (matched == null) {
                // The process may have been restarted while the browser was
                // open; restore the persisted pending session and retry.
                if (restoreLocked(now)) {
                    matched = findMatchLocked(callbackUri);
                }
            }
            if (matched == null) {
                return null;
            }
            matched.claimed = true;
            matched.callbackUri = callbackUri;
            return new Claim(matched.generation, matched.virtualPackage,
                    matched.userId, matched.callbackUri);
        }
    }

    private static Session findMatchLocked(Uri callbackUri) {
        Session matched = null;
        for (Session session : SESSIONS) {
            if (session.claimed || session.completed) {
                continue;
            }
            if (!OAuthCallbackValidator.matches(
                    session.authUri, session.expectedRedirectUri, callbackUri)) {
                continue;
            }
            if (matched != null) {
                return null;
            }
            matched = session;
        }
        if (matched == null) {
            String cbHost = callbackUri.getHost() == null
                    ? "" : callbackUri.getHost().toLowerCase(Locale.US);
            for (Session session : SESSIONS) {
                if (session.claimed || session.completed) continue;
                if (("cct." + session.virtualPackage.toLowerCase(Locale.US)).equals(cbHost)) {
                    matched = session;
                    break;
                }
            }
        }
        return matched;
    }

    public static void complete(long generation) {
        Runnable listener;
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            purgeLocked(now);
            Session session = findGenerationLocked(generation);
            if (session == null) {
                return;
            }
            session.claimed = true;
            session.completed = true;
            session.completedAt = now;
            clearPersistedLocked();
            listener = sCompletionListener;
        }
        if (listener != null) {
            try {
                listener.run();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void release(long generation) {
        synchronized (LOCK) {
            Session session = findGenerationLocked(generation);
            if (session != null && !session.completed) {
                session.claimed = false;
            }
        }
    }

    public static boolean isCompleted(String virtualPackage, int userId) {
        if (virtualPackage == null) {
            return false;
        }
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            purgeLocked(now);
            for (Session session : SESSIONS) {
                if (session.completed
                        && session.userId == userId
                        && session.virtualPackage.equals(virtualPackage)) {
                    return true;
                }
            }
            return false;
        }
    }

    public static Uri getCompletedCallbackUri(String virtualPackage, int userId) {
        if (virtualPackage == null) {
            return null;
        }
        synchronized (LOCK) {
            for (Session session : SESSIONS) {
                if (session.completed
                        && session.userId == userId
                        && session.virtualPackage.equals(virtualPackage)) {
                    return session.callbackUri;
                }
            }
            return null;
        }
    }

    public static void clear(String virtualPackage, int userId) {
        if (virtualPackage == null || userId < 0) {
            return;
        }
        synchronized (LOCK) {
            removeTargetLocked(virtualPackage, userId);
            clearPersistedLocked();
        }
    }

    private static Session findGenerationLocked(long generation) {
        for (Session session : SESSIONS) {
            if (session.generation == generation) {
                return session;
            }
        }
        return null;
    }

    private static void removeTargetLocked(String virtualPackage, int userId) {
        Iterator<Session> iterator = SESSIONS.iterator();
        while (iterator.hasNext()) {
            Session session = iterator.next();
            if (session.userId == userId && session.virtualPackage.equals(virtualPackage)) {
                iterator.remove();
            }
        }
    }

    private static void purgeLocked(long now) {
        Iterator<Session> iterator = SESSIONS.iterator();
        while (iterator.hasNext()) {
            Session session = iterator.next();
            long age = now - session.startedAt;
            if (age < 0L || age > SESSION_TTL_MS) {
                iterator.remove();
                continue;
            }
            if (session.completed) {
                long completedAge = now - session.completedAt;
                if (completedAge < 0L || completedAge > COMPLETED_TTL_MS) {
                    iterator.remove();
                }
            }
        }
    }

    private static void persistLocked(Uri authUri, Uri expectedRedirectUri,
                                      String virtualPackage, int userId) {
        try {
            Context context = sAppContext;
            if (context == null) {
                return;
            }
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit()
                    .putString(KEY_AUTH_URI, authUri.toString())
                    .putString(KEY_REDIRECT_URI, expectedRedirectUri.toString())
                    .putString(KEY_PACKAGE, virtualPackage)
                    .putInt(KEY_USER_ID, userId)
                    .putLong(KEY_STARTED_WALL_MS, System.currentTimeMillis())
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static boolean restoreLocked(long nowElapsed) {
        try {
            Context context = sAppContext;
            if (context == null) {
                return false;
            }
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String authUriStr = prefs.getString(KEY_AUTH_URI, null);
            String redirectUriStr = prefs.getString(KEY_REDIRECT_URI, null);
            String pkg = prefs.getString(KEY_PACKAGE, null);
            long startedWallMs = prefs.getLong(KEY_STARTED_WALL_MS, 0L);
            if (authUriStr == null || redirectUriStr == null
                    || pkg == null || pkg.trim().isEmpty() || startedWallMs <= 0L) {
                return false;
            }
            long wallAge = System.currentTimeMillis() - startedWallMs;
            if (wallAge < 0L || wallAge > SESSION_TTL_MS) {
                clearPersistedLocked();
                return false;
            }
            int userId = prefs.getInt(KEY_USER_ID, 0);
            removeTargetLocked(pkg, userId);
            long generation = nextGeneration++;
            if (nextGeneration <= 0L) {
                nextGeneration = 1L;
            }
            SESSIONS.add(new Session(
                    generation,
                    Uri.parse(authUriStr),
                    Uri.parse(redirectUriStr),
                    pkg,
                    userId,
                    nowElapsed));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void clearPersistedLocked() {
        try {
            Context context = sAppContext;
            if (context == null) {
                return;
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    public static final class Claim {
        public final long generation;
        public final String virtualPackage;
        public final int userId;
        public final Uri callbackUri;

        Claim(long generation, String virtualPackage, int userId, Uri callbackUri) {
            this.generation = generation;
            this.virtualPackage = virtualPackage;
            this.userId = userId;
            this.callbackUri = callbackUri;
        }
    }

    private static final class Session {
        final long generation;
        final Uri authUri;
        final Uri expectedRedirectUri;
        final String virtualPackage;
        final int userId;
        final long startedAt;
        Uri callbackUri;
        boolean claimed;
        boolean completed;
        long completedAt;

        Session(long generation,
                Uri authUri,
                Uri expectedRedirectUri,
                String virtualPackage,
                int userId,
                long startedAt) {
            this.generation = generation;
            this.authUri = authUri;
            this.expectedRedirectUri = expectedRedirectUri;
            this.virtualPackage = virtualPackage;
            this.userId = userId;
            this.startedAt = startedAt;
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
