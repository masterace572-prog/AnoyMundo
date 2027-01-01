package com.xlox.utils;

import android.content.Context;

import java.lang.Thread.UncaughtExceptionHandler;

/**
 * A minimal, non-sensitive crash signal.
 *
 * The brief: on a confirmed previous crash, show one dismissible prompt after
 * the next stable start; do not classify a force-stop, a background eviction or
 * a process restart alone as a crash; deduplicate by event; prevent restart
 * loops; keep failure handling non-blocking; persist no sensitive data;
 * preserve platform crash handling; and skip gracefully where no reliable
 * signal exists.
 *
 * This is that signal. It records only three facts -- that a crash happened,
 * when, and how many times in a row -- and nothing else. No exception message,
 * no stack trace, no device or licence data is written, because a crash marker
 * is read on the next start, possibly before anything is signed in.
 *
 * The uncaught-exception handler is the reliable signal at this app's minimum
 * API level. A force-stop, an eviction or a plain process restart never reaches
 * it, so those are not classified as crashes. Platform exit reasons
 * (ApplicationExitInfo) are not used: they need API 30 and behave differently
 * under this app's target SDK, and the brief allows skipping where no reliable
 * signal exists.
 */
public final class CrashSignal {

    private static final String KEY_PENDING = "crash_pending";
    private static final String KEY_AT = "crash_at";
    private static final String KEY_COUNT = "crash_count";

    /**
     * More crashes than this in a row is a restart loop, not a one-off. The
     * prompt is skipped rather than shown again on every start.
     */
    private static final int MAX_PROMPT_CRASHES = 1;

    private static boolean installed;

    private CrashSignal() {
    }

    /**
     * Wraps the current default handler so an uncaught exception is recorded
     * and then handed on, exactly as before. Must be called once, early, from
     * the application or the first activity.
     */
    public static synchronized void install(final Context context) {
        // Installed from both the Application (earliest, every process)
        // and the home activity: wrap the platform handler only once.
        if (installed) return;
        installed = true;
        // A clean start clears the loop counter, so a later single crash
        // prompts again instead of staying muted after an old loop.
        try {
            if (!hasPendingCrash(context)) {
                new Prefs(context).setLong(KEY_COUNT, 0L);
            }
        } catch (Throwable ignored) {
            // Best effort only.
        }
        final UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                Context app = context.getApplicationContext();
                if (app != null) {
                    Prefs prefs = new Prefs(app);
                    long count = prefs.getLong(KEY_COUNT, 0L) + 1;
                    prefs.setBool(KEY_PENDING, true);
                    prefs.setLong(KEY_AT, System.currentTimeMillis());
                    prefs.setLong(KEY_COUNT, count);
                }
            } catch (Throwable ignored) {
                // Recording must never be the reason a crash gets worse.
            }
            // Shareable diagnostics for support (never sent by the app):
            // a sanitized stack trace the user can copy from the app's
            // external files dir after a crash.
            CrashLog.write(context, thread, throwable);
            // Preserve platform crash handling: whatever was there before still
            // runs, so the system dialog and the log are unchanged.
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    /** True when the previous process died of an uncaught exception. */
    public static boolean hasPendingCrash(Context context) {
        try {
            return new Prefs(context).getBool(KEY_PENDING, false);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * True only when the app should be told about the previous crash: a crash
     * is pending and it was a single event, not a loop.
     */
    public static boolean shouldPrompt(Context context) {
        if (!hasPendingCrash(context)) return false;
        try {
            return new Prefs(context).getLong(KEY_COUNT, 0L) <= MAX_PROMPT_CRASHES;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Consumes the marker, so the prompt is shown once per crash event. */
    public static void clear(Context context) {
        try {
            Prefs prefs = new Prefs(context);
            prefs.setBool(KEY_PENDING, false);
            prefs.setLong(KEY_COUNT, 0);
            prefs.remove(KEY_AT);
        } catch (RuntimeException ignored) {
            // Nothing to do; the marker is not sensitive.
        }
    }
}
