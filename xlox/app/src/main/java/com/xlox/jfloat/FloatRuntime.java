package com.xlox.jfloat;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Owns the Java floating mode overlay lifecycle for the loader UI:
 *
 *   begin()      - start the Overlay service (ESP canvas + socket server).
 *                  Called right before the game launch so the server is
 *                  already listening when the container loads libJava.so.
 *   showMenu()   - start the floating icon / mod menu (and stop it cleanly).
 *   stop()       - tear everything down (game stopped or launch failed).
 *
 * The menu appears MENU_DELAY_MS after the game is confirmed launched.
 */
public final class FloatRuntime {

    private static final String TAG = "FloatRuntime";

    /** The floating menu opens ~5 s after the game has launched. */
    public static final long MENU_DELAY_MS = 5000L;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static boolean active;
    private static boolean menuShown;

    private static final Runnable showMenu = new Runnable() {
        @Override
        public void run() {
            Context app = pendingApp;
            if (!active || app == null) return;
            menuShown = true;
            try {
                app.startService(new Intent(app, FloatMenu.class));
                Log.i(TAG, "Floating menu shown");
            } catch (Throwable t) {
                Log.e(TAG, "Could not start the floating menu", t);
            }
        }
    };

    private static Context pendingApp;

    private FloatRuntime() {
    }

    public static synchronized boolean isActive() {
        return active;
    }

    /** Start the socket server + transparent ESP canvas. Idempotent. */
    public static synchronized void begin(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (active) return;
        active = true;
        menuShown = false;
        try {
            app.startService(new Intent(app, Overlay.class));
            Log.i(TAG, "Java floating mode: overlay server starting");
        } catch (Throwable t) {
            active = false;
            Log.e(TAG, "Could not start the overlay service", t);
        }
    }

    /** Show the floating icon/menu MENU_DELAY_MS from now (once per begin()). */
    public static synchronized void scheduleMenu(Context context) {
        if (!active) return;
        pendingApp = context.getApplicationContext();
        main.removeCallbacks(showMenu);
        main.postDelayed(showMenu, MENU_DELAY_MS);
    }

    public static synchronized void stop(Context context) {
        if (!active && !menuShown) return;
        active = false;
        menuShown = false;
        main.removeCallbacks(showMenu);
        Context app = context.getApplicationContext();
        try {
            FloatAim.AimbotFOV(false);
        } catch (Throwable ignored) {
            // Native lib may not be loaded in this process state; stopping wins.
        }
        try {
            app.stopService(new Intent(app, FloatAim.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, FloatMenu.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, Overlay.class));
        } catch (Throwable ignored) {
        }
        pendingApp = null;
        Log.i(TAG, "Java floating mode stopped");
    }
}
