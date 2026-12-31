// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.lang.reflect.Field;
import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Optional stream-protection helper. When enabled, it applies FLAG_SECURE to
 * the host's private overlay windows and calls {@link SurfaceView#setSecure}
 * on guest SurfaceViews. It is not required by the virtualization core.
 */
public final class MundoStreamproofGuard {

    private static volatile boolean sEnabled;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private MundoStreamproofGuard() {
    }

    public static boolean isEnabled() {
        return sEnabled;
    }

    public static void setEnabled(boolean enabled, Activity activity) {
        sEnabled = enabled;
        if (MundoNative.isLoaded()) {
            try {
                MundoNative.nativeSetStreamproof(enabled);
            } catch (Throwable ignored) {
            }
        }
        applyNow(activity);
    }

    public static void applyNow(final Activity activity) {
        final boolean enabled = sEnabled;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                applyToActivity(activity, enabled);
            }
        });
    }

    private static void applyToActivity(Activity activity, boolean secure) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            View decor = window.getDecorView();
            if (decor instanceof ViewGroup) {
                applyToViews((ViewGroup) decor, secure, 0);
            }
        }
        try {
            Class<?> global = Class.forName("android.view.WindowManagerGlobal");
            Object instance = global.getMethod("getInstance").invoke(null);
            Field viewsField = global.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            List<?> views = (List<?>) viewsField.get(instance);
            if (views == null) {
                return;
            }
            for (Object obj : views) {
                if (!(obj instanceof View)) {
                    continue;
                }
                View view = (View) obj;
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (!(lp instanceof WindowManager.LayoutParams)) {
                    continue;
                }
                WindowManager.LayoutParams wlp = (WindowManager.LayoutParams) lp;
                if (wlp.type < 1000) {
                    continue;
                }
                if (secure) {
                    wlp.flags |= WindowManager.LayoutParams.FLAG_SECURE;
                } else {
                    wlp.flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
                }
                WindowManager wm = (WindowManager) view.getContext()
                        .getSystemService("window");
                if (wm != null) {
                    wm.updateViewLayout(view, wlp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyToViews(ViewGroup group, boolean secure, int depth) {
        if (group == null || depth > 8) {
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof SurfaceView) {
                try {
                    ((SurfaceView) child).setSecure(secure);
                } catch (Throwable ignored) {
                }
            } else if (child instanceof ViewGroup) {
                applyToViews((ViewGroup) child, secure, depth + 1);
            }
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
