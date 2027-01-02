package com.xlox.utils;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Bounded, privacy-safe ring log of the most recent web-login flow.
 *
 * <p>Records only coarse event tags, scheme/host labels (never paths, queries,
 * fragments, cookies, keys, or tokens), and integer status codes so on-device
 * support reports can distinguish routing misses from callback delivery drops.</p>
 */
public final class GameWebTrace {
    private static final String FILE_NAME = "web_auth_trace.txt";
    private static final int MAX_BYTES = 480;
    private static final Object LOCK = new Object();

    private GameWebTrace() { }

    public static void reset(Context ctx, String startTag) {
        if (ctx == null) return;
        write(ctx, sanitize(startTag));
    }

    public static void append(Context ctx, String token) {
        if (ctx == null) return;
        String clean = sanitize(token);
        if (clean.isEmpty()) return;
        synchronized (LOCK) {
            String prev = readLocked(ctx);
            String next = prev.isEmpty() ? clean : prev + " | " + clean;
            if (next.length() > MAX_BYTES) {
                int cut = next.indexOf(" | ", next.length() - MAX_BYTES);
                next = cut >= 0 ? next.substring(cut + 3) : next.substring(next.length() - MAX_BYTES);
            }
            writeLocked(ctx, next);
        }
    }

    public static String read(Context ctx) {
        if (ctx == null) return "";
        synchronized (LOCK) {
            return readLocked(ctx);
        }
    }

    private static void write(Context ctx, String content) {
        synchronized (LOCK) {
            writeLocked(ctx, content);
        }
    }

    private static File file(Context ctx) {
        Context app = ctx.getApplicationContext();
        return new File((app != null ? app : ctx).getFilesDir(), FILE_NAME);
    }

    private static String readLocked(Context ctx) {
        File f = file(ctx);
        if (!f.isFile()) return "";
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(line);
            }
            return sb.toString().trim();
        } catch (IOException | RuntimeException ignored) {
            return "";
        }
    }

    private static void writeLocked(Context ctx, String content) {
        File target = file(ctx);
        File tmp = new File(target.getParentFile(), FILE_NAME + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp, false)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (IOException | RuntimeException ignored) {
            return;
        }
        try {
            FileReplace.replace(tmp, target);
        } catch (IOException | RuntimeException ignored) {
            // Best-effort diagnostics only.
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    private static String sanitize(String raw) {
        if (raw == null) return "";
        String cleaned = raw.replaceAll("[^a-zA-Z0-9._:=,/\\- ]", "").trim();
        return cleaned.length() > 120 ? cleaned.substring(0, 120) : cleaned;
    }
}
