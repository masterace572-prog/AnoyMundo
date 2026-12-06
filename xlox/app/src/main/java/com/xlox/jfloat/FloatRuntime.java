package com.xlox.jfloat;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;
import android.util.Log;

import com.xlox.utils.LibManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

/**
 * Owns the Java floating mode overlay lifecycle for the loader UI:
 *
 *   begin()       - start the Overlay service (ESP canvas + socket server).
 *                   Called right before the game launch so the server is
 *                   already listening when the daemon attaches.
 *   startDaemon() - execute the library package's sock64 ESP daemon with
 *                   0777 permissions once the game is running; it finds the
 *                   virtual game process and connects to the socket server.
 *   showMenu()    - start the floating icon / mod menu (and stop it cleanly).
 *   stop()        - tear everything down (game stopped or launch failed).
 *
 * The menu appears MENU_DELAY_MS after the game has launched.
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

    /** The sock64 ESP daemon process (Java floating mode only). */
    private static Process daemon;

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

    /**
     * Execute the library package's sock64 ESP daemon. It runs as the
     * loader's uid, finds the virtual game process (same uid - the container
     * hosts it) and connects to the Overlay socket server. Idempotent.
     */
    public static synchronized void startDaemon(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (!active || daemon != null) return;
        File sock = LibManager.sock64File(app);
        if (!sock.isFile()) {
            Log.w(TAG, "sock64 missing from the library package - ESP daemon not started");
            return;
        }
        try {
            // The ESP daemon is executed, not dlopen()'d: it needs 0777.
            Os.chmod(sock.getAbsolutePath(), 0777);
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            sock.setExecutable(true, false);
        }
        try {
            Process process = new ProcessBuilder(sock.getAbsolutePath())
                    .directory(sock.getParentFile())
                    .redirectErrorStream(true)
                    .start();
            daemon = process;
            // Drain the daemon's output into logcat so a full pipe can never
            // stall it, and ESP problems stay visible in bug reports.
            Thread drain = new Thread(() -> {
                try (BufferedReader in = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = in.readLine()) != null) Log.d(TAG, "sock64: " + line);
                } catch (Throwable ignored) {
                    // Daemon died or was stopped; the drain ends with it.
                }
            }, "jfloat-sock64");
            drain.setDaemon(true);
            drain.start();
            Log.i(TAG, "sock64 ESP daemon started");
        } catch (Throwable t) {
            daemon = null;
            Log.e(TAG, "Could not execute sock64", t);
        }
    }

    private static synchronized void stopDaemon() {
        Process process = daemon;
        daemon = null;
        if (process != null) {
            try {
                process.destroy();
            } catch (Throwable ignored) {
            }
        }
    }

    public static synchronized void stop(Context context) {
        if (!active && !menuShown && daemon == null) return;
        active = false;
        menuShown = false;
        main.removeCallbacks(showMenu);
        stopDaemon();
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
