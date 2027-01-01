package com.xlox.utils;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A shareable crash log for support tickets.
 *
 * <p>The uncaught-exception handler ({@link CrashSignal}) records only a
 * marker by design; that is not enough to diagnose a crash on a new
 * Android release. This writer additionally saves a compact, sanitized
 * stack trace (exception class, truncated message with URLs redacted,
 * and up to 40 frames) to {@code crash_last.txt} in the app-specific
 * external files dir — a location the user can open in any file manager
 * and share manually. The previous crash is kept as
 * {@code crash_prev.txt}. The app itself never sends this file anywhere;
 * sharing is always the user's own action.</p>
 *
 * <p>Every step is guarded: recording a crash must never make it worse,
 * and the platform crash handling that follows is unchanged.</p>
 */
public final class CrashLog {

    private static final String TAG = "CrashLog";
    private static final String LAST = "crash_last.txt";
    private static final String PREV = "crash_prev.txt";
    private static final int MAX_FRAMES = 40;
    private static final int MAX_MESSAGE_CHARS = 300;
    private static final int MAX_CAUSES = 5;
    private static final Pattern URL = Pattern.compile("https?://\\S+");

    private CrashLog() { }

    /**
     * Writes the crash record; never throws. Mirrored to both the
     * app-specific external files dir (shareable from a file manager in
     * the host process) and the internal files dir: inside the virtual
     * game process the external dir may be container-redirected, and
     * the internal copy is the one that always lands in the loader's
     * own storage.
     */
    public static void write(Context context, Thread thread, Throwable throwable) {
        try {
            if (context == null || throwable == null) return;
            String body = format(thread, throwable);
            File external = externalDir(context);
            if (external != null) writeRotated(external, body);
            File internal = null;
            try {
                internal = context.getFilesDir();
            } catch (Throwable ignored) {
                internal = null;
            }
            if (internal != null && !samePath(external, internal)) {
                writeRotated(internal, body);
            }
        } catch (Throwable ignored) {
            // Recording must never be the reason a crash gets worse.
        }
    }

    private static boolean samePath(File a, File b) {
        if (a == null || b == null) return false;
        try {
            return a.getCanonicalFile().equals(b.getCanonicalFile());
        } catch (Throwable ignored) {
            return a.getAbsolutePath().equals(b.getAbsolutePath());
        }
    }

    private static File externalDir(Context context) {
        try {
            return context.getExternalFilesDir(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void writeRotated(File dir, String body) {
        try {
            if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) return;
            File last = new File(dir, LAST);
            File prev = new File(dir, PREV);
            deleteQuietly(prev);
            if (last.isFile()) {
                try {
                    last.renameTo(prev);
                } catch (Throwable ignored) {
                    // Keeping the previous crash is best effort.
                }
            }
            File temp = new File(dir, LAST + ".tmp");
            try (OutputStream out = new FileOutputStream(temp, false)) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
                out.flush();
                try {
                    ((FileOutputStream) out).getFD().sync();
                } catch (IOException ignored) {
                    // Best effort durability.
                }
            } catch (IOException e) {
                deleteQuietly(temp);
                Log.w(TAG, "Could not write the crash log");
                return;
            }
            if (!temp.renameTo(last)) {
                deleteQuietly(last);
                if (!temp.renameTo(last)) {
                    Log.w(TAG, "Could not move the crash log into place");
                    deleteQuietly(temp);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not write the crash log (" + t.getClass().getSimpleName() + ")");
        }
    }

    private static String format(Thread thread, Throwable throwable) {
        StringBuilder b = new StringBuilder(1024);
        try {
            b.append("time=")
                    .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()))
                    .append('\n');
        } catch (Throwable ignored) {
            b.append("time=?\n");
        }
        b.append("process=").append(processName()).append('\n');
        b.append("thread=").append(thread == null ? "?" : thread.getName()).append('\n');
        int framesLeft = MAX_FRAMES;
        Throwable current = throwable;
        for (int depth = 0; current != null && depth < MAX_CAUSES; depth++) {
            b.append("error=").append(current.getClass().getName()).append('\n');
            String message = current.getMessage();
            if (message != null && !message.isEmpty()) {
                b.append("message=").append(sanitize(message)).append('\n');
            }
            StackTraceElement[] frames = current.getStackTrace();
            if (frames != null) {
                int shown = Math.min(frames.length, framesLeft);
                for (int i = 0; i < shown; i++) {
                    b.append("  at ").append(frames[i].toString()).append('\n');
                }
                framesLeft -= shown;
            }
            current = current.getCause();
            if (current != null) b.append("caused by:\n");
        }
        return b.toString();
    }

    /** Truncates and redacts URLs so a message can never carry a login link. */
    private static String sanitize(String message) {
        String clean = URL.matcher(message).replaceAll("<url>");
        clean = clean.replace('\n', ' ').replace('\r', ' ');
        if (clean.length() > MAX_MESSAGE_CHARS) {
            clean = clean.substring(0, MAX_MESSAGE_CHARS) + "...";
        }
        return clean;
    }

    private static String processName() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                String name = Application.getProcessName();
                return name == null ? "" : name;
            } catch (Throwable ignored) {
                return "";
            }
        }
        return "";
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Log.w(TAG, "Could not delete " + file.getName());
        }
    }
}
