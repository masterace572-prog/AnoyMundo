package com.xlox.utils;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * The Launch mode chosen in Settings: Normal loads libbgmi.so into the game,
 * Java floating loads libJava.so and opens the floating menu in the game.
 *
 * A plain file (like LibManager's error file), never SharedPreferences: the
 * virtual game process reads it and SharedPreferences caches are per-process,
 * while a file has no cache and is visible immediately in every process.
 */
public final class LaunchMode {

    public static final String NORMAL = "normal";
    public static final String JAVA = "java";

    private static final String TAG = "LaunchMode";
    private static final String FILE_NAME = "launch_mode.txt";

    private LaunchMode() {
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    /** Normal unless the Java floating mode was chosen. Never throws. */
    public static String read(Context context) {
        InputStream in = null;
        try {
            File f = file(context);
            if (!f.isFile() || f.length() > 64) return NORMAL;
            in = new FileInputStream(f);
            byte[] buffer = new byte[(int) f.length()];
            int read = in.read(buffer);
            String value = read > 0 ? new String(buffer, 0, read, "UTF-8").trim() : "";
            return JAVA.equals(value) ? JAVA : NORMAL;
        } catch (Throwable t) {
            return NORMAL;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static boolean isJava(Context context) {
        return JAVA.equals(read(context));
    }

    /** Temp file + rename, so a game process never reads a half-written mode. */
    public static void set(Context context, String mode) {
        String value = JAVA.equals(mode) ? JAVA : NORMAL;
        File target = file(context);
        File temp = new File(context.getFilesDir(), FILE_NAME + ".tmp");
        OutputStream out = null;
        try {
            out = new FileOutputStream(temp, false);
            out.write(value.getBytes("UTF-8"));
            out.flush();
            ((FileOutputStream) out).getFD().sync();
            out.close();
            out = null;
            if (target.exists() && !target.delete()) {
                Log.w(TAG, "Could not replace " + target.getName());
            }
            if (!temp.renameTo(target)) {
                Log.w(TAG, "Could not store the launch mode");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not store the launch mode: " + t);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
            if (temp.exists()) temp.delete();
        }
    }
}
