package com.xlox.utils;

import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Cancellation and a wall-clock budget for one screen's update work.
 * Closing a screen closes its socket too, not just its UI callbacks. No Android
 * dependencies: the cancellation/deadline behaviour is exercised on the JVM.
 */
public final class UpdateRequest implements AutoCloseable {
    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "update-deadline");
        thread.setDaemon(true);
        return thread;
    });
    private static final java.util.concurrent.ExecutorService CLOSER = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "update-close");
        thread.setDaemon(true);
        return thread;
    });

    private boolean cancelled;
    private boolean expired;
    private boolean operationClosed;
    private long operationStartedNanos;
    private long timeoutNanos;
    private boolean hasDeadline;
    private long generation;
    private HttpURLConnection active;
    private ScheduledFuture<?> alarm;

    /** Starts a new operation; checks and downloads may reuse this screen token sequentially. */
    public synchronized void begin(long timeoutMs) throws InterruptedIOException {
        if (timeoutMs <= 0L) throw new IllegalArgumentException("Update timeout must be positive");
        if (cancelled || Thread.currentThread().isInterrupted()) check();
        if (active != null || alarm != null) {
            check();
            throw new IllegalStateException("Update request already in use");
        }
        // close() invalidates the old operation but deliberately allows the
        // same screen token to be reused for a fresh request.
        if (!operationClosed) check();
        operationClosed = false;
        expired = false;
        operationStartedNanos = System.nanoTime();
        // Keep a duration rather than adding it to nanoTime. nanoTime is only
        // meaningful as a difference, and a very large timeout must not wrap
        // into an immediately-expired absolute deadline.
        timeoutNanos = TimeUnit.MILLISECONDS.toNanos(timeoutMs);
        hasDeadline = true;
        long current = ++generation;
        alarm = TIMER.schedule(() -> expire(current), timeoutMs, TimeUnit.MILLISECONDS);
    }

    private void expire(long current) {
        HttpURLConnection connection;
        synchronized (this) {
            if (current != generation || alarm == null) return;
            expired = true;
            connection = active;
            active = null;
            notifyAll();
        }
        disconnectAsync(connection);
    }

    public void cancel() {
        HttpURLConnection connection;
        synchronized (this) {
            cancelled = true;
            operationClosed = true;
            ++generation; // an already queued timer must not touch a later operation
            if (alarm != null) alarm.cancel(false);
            alarm = null;
            hasDeadline = false;
            connection = active;
            active = null;
            notifyAll();
        }
        // Some Android HTTP implementations close synchronously under a read
        // lock. Never let disconnect block the main/UI thread.
        disconnectAsync(connection);
    }

    public synchronized boolean isCancelled() {
        return cancelled;
    }

    public synchronized void check() throws InterruptedIOException {
        if (cancelled || Thread.currentThread().isInterrupted()) {
            throw new InterruptedIOException("Update request cancelled");
        }
        if (operationClosed) throw new InterruptedIOException("Update request closed");
        if (expired) throw new SocketTimeoutException("Update request deadline exceeded");
        if (hasDeadline) {
            long elapsed = System.nanoTime() - operationStartedNanos;
            if (elapsed >= timeoutNanos) {
                expired = true;
                HttpURLConnection connection = active;
                active = null;
                disconnectAsync(connection);
                throw new SocketTimeoutException("Update request deadline exceeded");
            }
        }
    }

    public synchronized int timeout(int maximumMs) throws InterruptedIOException {
        if (maximumMs <= 0) throw new IllegalArgumentException("Timeout maximum must be positive");
        check();
        if (!hasDeadline) return maximumMs;
        long elapsed = System.nanoTime() - operationStartedNanos;
        long leftNanos = timeoutNanos - elapsed;
        if (leftNanos <= 0L) {
            check();
            throw new SocketTimeoutException("Update request deadline exceeded");
        }
        long left = Math.max(1L, TimeUnit.NANOSECONDS.toMillis(leftNanos));
        return (int) Math.min((long) maximumMs, left);
    }

    /** Register BEFORE connect/getResponseCode so cancellation covers waiting for headers too. */
    public synchronized void attach(HttpURLConnection connection) throws InterruptedIOException {
        if (connection == null) throw new IllegalArgumentException("Connection is required");
        check();
        if (active != null && active != connection) {
            throw new IllegalStateException("Another update connection is still attached");
        }
        active = connection;
    }

    public synchronized void detach(HttpURLConnection connection) {
        if (active == connection) active = null;
    }

    /** Interruptible retry backoff; cancelling a screen wakes it immediately. */
    public synchronized void pause(long millis) throws InterruptedIOException {
        if (millis < 0L) throw new IllegalArgumentException("Retry delay must not be negative");
        check();
        long pauseNanos = TimeUnit.MILLISECONDS.toNanos(millis);
        long pauseGeneration = generation;
        long started = System.nanoTime();
        while (System.nanoTime() - started < pauseNanos) {
            if (pauseGeneration != generation) {
                throw new InterruptedIOException("Update request closed");
            }
            check();
            long remaining = pauseNanos - (System.nanoTime() - started);
            long remainingMs = Math.max(1L, TimeUnit.NANOSECONDS.toMillis(remaining));
            long waitMs = Math.max(1L, Math.min(remainingMs, timeout(Integer.MAX_VALUE)));
            try {
                wait(waitMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new InterruptedIOException("Update retry interrupted");
            }
        }
        if (pauseGeneration != generation) throw new InterruptedIOException("Update request closed");
        check();
    }

    /** Release this operation's timer/socket without cancelling the whole screen. */
    @Override
    public void close() {
        HttpURLConnection connection;
        synchronized (this) {
            ++generation;
            if (alarm != null) alarm.cancel(false);
            alarm = null;
            hasDeadline = false;
            expired = false;
            operationClosed = true;
            connection = active;
            active = null;
            notifyAll();
        }
        if (connection != null) {
            try { connection.disconnect(); } catch (RuntimeException ignored) { }
        }
    }

    private static void disconnectAsync(HttpURLConnection connection) {
        if (connection == null) return;
        try {
            CLOSER.execute(() -> {
                try { connection.disconnect(); } catch (RuntimeException ignored) { }
            });
        } catch (RuntimeException ignored) {
            // The executor is process-lifetime; this is only a last-resort
            // cleanup path if the VM is already shutting down.
            try { connection.disconnect(); } catch (RuntimeException ignoredAgain) { }
        }
    }
}
