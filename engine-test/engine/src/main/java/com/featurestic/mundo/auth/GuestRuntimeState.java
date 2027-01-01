// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Process-global guest Application/Context references and the Google Sign-In
 * ActivityThread result callback used by the auth compatibility layer.
 */
public final class GuestRuntimeState {
    public static volatile Application guestApplication;
    public static volatile Context guestContext;
    public static volatile boolean callbackInstalled;

    private GuestRuntimeState() {
    }

    public static synchronized void installGoogleSignInCallback() {
        if (callbackInstalled) {
            return;
        }
        try {
            Class<?> cls = Class.forName("android.app.ActivityThread");
            Method currentActivityThread = cls.getDeclaredMethod("currentActivityThread");
            currentActivityThread.setAccessible(true);
            Object activityThread = currentActivityThread.invoke(null);
            if (activityThread == null) {
                return;
            }
            Field mHField = cls.getDeclaredField("mH");
            mHField.setAccessible(true);
            Handler handler = (Handler) mHField.get(activityThread);
            if (handler == null) {
                return;
            }
            Field mCallbackField = Handler.class.getDeclaredField("mCallback");
            mCallbackField.setAccessible(true);
            final Handler.Callback callback = (Handler.Callback) mCallbackField.get(handler);
            mCallbackField.set(handler, new Handler.Callback() {
                @Override
                public boolean handleMessage(Message message) {
                    return GuestRuntimeState.handleMessage(callback, message);
                }
            });
            callbackInstalled = true;
            Log.i("MundoRuntime", "Installed ActivityThread.mH GoogleSignIn result callback");
        } catch (Throwable th) {
            Log.w("MundoRuntime", "installHCallback failed", th);
        }
    }

    public static boolean handleMessage(Handler.Callback callback, Message message) {
        if (message != null) {
            int what = message.what;
            try {
                if (what == 159 && message.obj != null) {
                    List list = GoogleSignInHelper.a(message.obj);
                    if (list != null) {
                        for (Object item : list) {
                            if (item != null && item.getClass().getName().endsWith(".ActivityResultItem")) {
                                List results = null;
                                try {
                                    Field field = item.getClass().getDeclaredField("mResultInfoList");
                                    field.setAccessible(true);
                                    Object value = field.get(item);
                                    if (value instanceof List) {
                                        results = (List) value;
                                    }
                                } catch (Throwable ignored) {
                                }
                                if (results != null) {
                                    for (Object result : results) {
                                        GoogleSignInHelper.b(result);
                                    }
                                }
                            }
                        }
                    }
                } else if (what == 108 && message.obj != null) {
                    Field resultsField = message.obj.getClass().getDeclaredField("results");
                    resultsField.setAccessible(true);
                    Object value = resultsField.get(message.obj);
                    if (value instanceof List) {
                        for (Object result : (List) value) {
                            if (result != null) {
                                Field dataField = result.getClass().getDeclaredField("mData");
                                dataField.setAccessible(true);
                                Intent data = (Intent) dataField.get(result);
                                if (data != null && data.hasExtra("com.featurestic.box.google_web_id_token")) {
                                    GoogleSignInHelper.a(data, true);
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return callback != null && callback.handleMessage(message);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
