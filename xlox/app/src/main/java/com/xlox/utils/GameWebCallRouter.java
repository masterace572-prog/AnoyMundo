package com.xlox.utils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Chains the SDK's existing activity handler, replacing only an outbound web Intent. */
public final class GameWebCallRouter implements InvocationHandler {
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
        // Registration can invoke a handler before it returns the previous
        // one. Never turn that transient state into a game-launch crash.
        if (delegate == null) return defaultValue(method);
        Object[] forwarded = arguments;
        if (arguments != null) {
            for (int i = 0; i < arguments.length; i++) {
                Object replacement;
                try {
                    replacement = redirector.redirect(arguments[i]);
                } catch (Throwable ignored) {
                    // A routing hook must fail open: give the SDK its original
                    // arguments rather than preventing the game's own call.
                    forwarded = arguments;
                    break;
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
            Throwable cause = e.getCause();
            throw cause != null ? cause : e;
        }
    }

    /** Value a Java reflection proxy must return for an unchained primitive call. */
    static Object defaultValue(Method method) {
        Class<?> type = method.getReturnType();
        if (!type.isPrimitive() || type == Void.TYPE) return null;
        if (type == Boolean.TYPE) return false;
        if (type == Character.TYPE) return '\0';
        if (type == Byte.TYPE) return (byte) 0;
        if (type == Short.TYPE) return (short) 0;
        if (type == Integer.TYPE) return 0;
        if (type == Long.TYPE) return 0L;
        if (type == Float.TYPE) return 0F;
        if (type == Double.TYPE) return 0D;
        return null;
    }
}
