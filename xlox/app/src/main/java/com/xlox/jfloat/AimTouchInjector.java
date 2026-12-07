package com.xlox.jfloat;

import android.app.Instrumentation;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;

/**
 * App-side aim-touch: injects a virtual finger drag into the game window.
 *
 * Works without root: the container hosts the game under the SAME uid as
 * this app, and InputManager allows injecting input into windows owned by
 * the caller's own uid without INJECT_EVENTS. The game-side payload's
 * /dev/input approach needs root; this path does not.
 *
 * All injection runs on a dedicated HandlerThread (Instrumentation forbids
 * the main thread and blocks on IPC), so the draw loop just posts the latest
 * finger position and moves on.
 */
public final class AimTouchInjector {

    private static final String TAG = "AimTouchInjector";

    private static HandlerThread thread;
    private static Handler handler;
    private static Instrumentation instr;

    private static boolean fingerDown;
    private static long downTime;
    private static float curX, curY;

    private AimTouchInjector() {
    }

    /** Latest desired finger state from the draw loop; coalesced on the
     * injection thread so a slow IPC never backs up the UI thread. */
    public static synchronized void update(final float x, final float y, final boolean engaged) {
        ensureThread();
        if (handler == null) return;
        final boolean wasDown = fingerDown;
        handler.removeCallbacksAndMessages(null); // keep only the newest frame
        handler.post(new Runnable() {
            @Override
            public void run() {
                handle(x, y, engaged, wasDown);
            }
        });
    }

    /** Lift the finger immediately (mode disarmed / overlay teardown). */
    public static synchronized void release() {
        ensureThread();
        if (handler == null) return;
        handler.removeCallbacksAndMessages(null);
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (fingerDown) {
                    inject(MotionEvent.ACTION_UP, curX, curY);
                }
                fingerDown = false;
            }
        });
    }

    private static void ensureThread() {
        if (thread != null) return;
        thread = new HandlerThread("aim-touch");
        thread.start();
        handler = new Handler(thread.getLooper());
        instr = new Instrumentation();
    }

    private static void handle(float x, float y, boolean engaged, boolean wasDown) {
        if (engaged) {
            if (!wasDown) {
                fingerDown = true;
                downTime = SystemClock.uptimeMillis();
                inject(MotionEvent.ACTION_DOWN, x, y);
            } else {
                inject(MotionEvent.ACTION_MOVE, x, y);
            }
            curX = x;
            curY = y;
        } else if (wasDown) {
            inject(MotionEvent.ACTION_UP, curX, curY);
            fingerDown = false;
        }
    }

    private static void inject(int action, float x, float y) {
        MotionEvent ev = null;
        try {
            long now = SystemClock.uptimeMillis();
            MotionEvent.PointerProperties props = new MotionEvent.PointerProperties();
            props.id = 0;
            props.toolType = MotionEvent.TOOL_TYPE_FINGER;
            MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
            coords.x = x;
            coords.y = y;
            coords.pressure = 1f;
            coords.size = 1f;
            coords.touchMajor = 6f;
            coords.touchMinor = 6f;
            ev = MotionEvent.obtain(downTime, now, action, 1,
                    new MotionEvent.PointerProperties[]{props},
                    new MotionEvent.PointerCoords[]{coords},
                    0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
            instr.sendPointerSync(ev);
        } catch (Throwable t) {
            // SecurityException if the window check ever fails, or the game
            // window is momentarily gone - never crash the overlay for aim.
            Log.w(TAG, "inject failed (action=" + action + ")", t);
        } finally {
            if (ev != null) ev.recycle();
        }
    }
}
