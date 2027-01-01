package com.xlox.utils;

import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Chains the SDK's existing activity handler, replacing only an outbound web Intent. */
public final class GameWebCallRouter implements InvocationHandler {
    private static final String TAG = "GameWebCallRouter";

    public interface Redirector {
        /** null means unchanged; non-Intent parameters must always return null. */
        Object redirect(Object argument);
    }

    public interface Registrar {
        InvocationHandler register(InvocationHandler handler);
    }

    private final Redirector redirector;
    private InvocationHandler previous;

    public GameWebCallRouter(Redirector redirector) {
        this.redirector = redirector;
    }

    /** Invocation cannot race the assignment of the returned previous handler. */
    public synchronized boolean install(Registrar registrar) {
        if (previous != null) return true;
        previous = registrar.register(this);
        return previous != null;
    }

    @Override
    public Object invoke(Object base, Method method, Object[] arguments) throws Throwable {
        InvocationHandler delegate;
        synchronized (this) {
            delegate = previous;
        }
        if (delegate == null) {
            // Not chained (yet): hand back a harmless default instead of
            // throwing into the game's activity call.
            return defaultResult(method.getReturnType());
        }
        Object[] forwarded = arguments;
        if (arguments != null) {
            for (int i = 0; i < arguments.length; i++) {
                Object replacement;
                try {
                    replacement = redirector.redirect(arguments[i]);
                } catch (Throwable t) {
                    // A routing failure must never break the game's call.
                    Log.w(TAG, "Redirector failed (" + t.getClass().getSimpleName() + ")");
                    replacement = null;
                }
                if (replacement != null) {
                    forwarded = arguments.clone();
                    forwarded[i] = replacement;
                    break;
                }
            }
        }
        try {
            // Preserve binder/resultTo, request code, options, return type and
            // every other argument. The existing SDK still does its wrapping.
            return delegate.invoke(base, method, forwarded);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /** Zero-ish result for primitive-returning service methods when unchained. */
    private static Object defaultResult(Class<?> type) {
        if (type == null || !type.isPrimitive()) return null;
        if (type == boolean.class) return Boolean.FALSE;
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == char.class) return Character.valueOf('\0');
        return null;
    }
}
