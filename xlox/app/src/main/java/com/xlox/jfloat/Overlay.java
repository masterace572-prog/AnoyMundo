package com.xlox.jfloat;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewConfiguration;
import android.view.WindowManager;

/**
 * Java floating mode: full-screen transparent overlay plus the Unix-socket
 * server ("\0somethingf") that the sock64 ESP daemon connects to.
 *
 * The daemon itself is executed by FloatRuntime once the game is running
 * (it needs the game process to exist); this service only listens and draws.
 */
public class Overlay extends Service {

    private static final String TAG = "JFloatOverlay";

    static volatile boolean nativeLoaded;

    static {
        try {
            System.loadLibrary("JavaFloat");
            nativeLoaded = true;
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "libJavaFloat.so failed to load", e);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private native boolean getReady();
    private native void Close();
    public static native boolean isConnected();
    public static native void DrawOn(ESPView espView, Canvas canvas);

    private WindowManager windowManager;
    private ESPView overlayView;

    @SuppressLint("StaticFieldLeak")
    public static Context ctx;

    /** Guards against a double service start (two canvases, two servers). */
    private static volatile boolean running;

    /** True while the ESP canvas + socket server are up (watchdog uses this
     * to resurrect the service if the system kills it mid-game). */
    public static boolean isRunning() {
        return running;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (running || !nativeLoaded) {
            Log.w(TAG, "Overlay already running (or native lib missing) - refusing a second start");
            stopSelf();
            return;
        }
        running = true;
        ctx = this;
        Start();
        windowManager = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        overlayView = new ESPView(ctx);
        DrawCanvas();
    }

    /** Never restarted on its own: a dead overlay must not resurrect mid-game. */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        running = false;
        try {
            if (nativeLoaded) Close();
        } catch (Throwable t) {
            Log.w(TAG, "Native close failed", t);
        }
        if (overlayView != null) {
            overlayView.halt();
            try {
                windowManager.removeView(overlayView);
            } catch (Throwable t) {
                Log.w(TAG, "Overlay view already gone", t);
            }
            overlayView = null;
        }
        ctx = null;
    }

    /** One server thread for the lifetime of the service. */
    private void Start() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Blocks in accept() until the game connects, then re-accepts
                    // if the game restarts; returns when the server socket dies.
                    boolean served = getReady();
                    Log.i(TAG, "Socket server exited (served=" + served + ")");
                } catch (Throwable t) {
                    Log.e(TAG, "Socket server failed", t);
                }
            }
        }, "jfloat-server").start();
    }

    private void DrawCanvas() {
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY;
        }

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, 0, getNavigationBarHeight(), LAYOUT_FLAG,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_FULLSCREEN, PixelFormat.RGBA_8888
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 0;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        windowManager.addView(overlayView, params);
    }

    private int getNavigationBarHeight() {
        boolean hasMenuKey = ViewConfiguration.get(this).hasPermanentMenuKey();
        int resourceId = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId > 0 && !hasMenuKey) {
            return getResources().getDimensionPixelSize(resourceId);
        }
        return 0;
    }

    public static boolean getConfig(String key) {
        if (ctx == null) return false;
        SharedPreferences sp = ctx.getSharedPreferences("espValue", Context.MODE_PRIVATE);
        return sp.getBoolean(key, false);
    }
}
