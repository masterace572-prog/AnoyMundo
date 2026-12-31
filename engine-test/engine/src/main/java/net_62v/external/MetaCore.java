// reverse by :- ZervexTeam Baap Of Featurestic xhut
package net_62v.external;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.featurestic.mundo.core.MundoEngine;

import java.lang.reflect.InvocationHandler;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Public SDK facade for initializing the engine and registering callbacks or
 * custom Binder service interpreters.
 */
public final class MetaCore {

    private static volatile IMundoProcessCallback sProcessCallback;

    private MetaCore() {
    }

    /**
     * Registers a handler under the exact service name (e.g. "activity").
     * Returns the previously registered handler (or a default forwarder)
     * so callers can chain, matching the compiled SDK contract.
     */
    public static InvocationHandler addServiceInterpreter(String serviceName,
                                             InvocationHandler handler) {
        return MundoEngine.addServiceInterpreter(serviceName, handler);
    }

    /** Registers a handler under "serviceName:tag"; returns previous handler. */
    public static InvocationHandler addServiceInterpreter(String serviceName, String tag,
                                             InvocationHandler handler) {
        return MundoEngine.addServiceInterpreter(serviceName + ":" + tag, handler);
    }

    public static void attachMetaBase(Context context) {
        MundoEngine.attachBaseContext(context);
    }

    public static Context getHostContext() {
        return MundoEngine.getHostContext();
    }

    public static IMundoProcessCallback getProcessLifecycleCallback() {
        return sProcessCallback;
    }

    public static void setProcessLifecycleCallback(IMundoProcessCallback callback) {
        sProcessCallback = callback;
        MundoEngine.registerCallback(callback);
        if (callback != null) {
            callback.onInitialized();
        }
    }

    /** Runs a task on the main thread and then notifies the process callback. */
    public static void registerCoreCallback(final Runnable runnable) {
        if (runnable == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                runnable.run();
                IMundoProcessCallback callback = sProcessCallback;
                if (callback != null) {
                    callback.onInitialized();
                }
            }
        });
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
