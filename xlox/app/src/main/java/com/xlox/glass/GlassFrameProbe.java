package com.xlox.glass;

import android.app.Activity;
import android.os.Build;
import android.os.Handler;

import android.view.FrameMetrics;
import android.view.Window;

import androidx.annotation.RequiresApi;

import java.util.Arrays;
import java.util.Locale;

/**
 * Stage 1 measurement: aggregates Window FrameMetrics (total frame duration)
 * into avg / p95 / p99 / jank share over a sliding window, reporting to the
 * lab overlay a few times a second and producing a copyable summary.
 *
 * Pure observer — it never touches the rendering path.
 */
@RequiresApi(24)
public final class GlassFrameProbe implements Window.OnFrameMetricsAvailableListener {

    public interface Listener {
        void onStats(String line);
    }

    private final long[] durations = new long[GlassTokens.PROBE_WINDOW];
    private final Handler handler = new Handler(android.os.Looper.getMainLooper());
    private int index;
    private int stored;
    private long frames;
    private Window window;
    private Listener listener;

    public void start(Activity activity, Listener listener) {
        this.listener = listener;
        if (Build.VERSION.SDK_INT < 24) {
            listener.onStats("Frame probe needs API 24+");
            return;
        }
        window = activity.getWindow();
        window.addOnFrameMetricsAvailableListener(this, handler);
    }

    public void stop(Activity activity) {
        if (window != null && Build.VERSION.SDK_INT >= 24) {
            try {
                window.removeOnFrameMetricsAvailableListener(this);
            } catch (IllegalArgumentException ignored) {
                // Listener was already gone; nothing to do.
            }
        }
        window = null;
        listener = null;
    }

    @Override
    public void onFrameMetricsAvailable(Window win, FrameMetrics metrics, int dropCount) {
        if (Build.VERSION.SDK_INT < 24) return;
        FrameMetrics copy = new FrameMetrics(metrics);
        durations[index] = copy.getMetric(FrameMetrics.TOTAL_DURATION);
        index = (index + 1) % durations.length;
        if (stored < durations.length) stored++;
        frames++;
        if (frames % GlassTokens.PROBE_REPORT_EVERY == 0 && listener != null) {
            listener.onStats(shortLine());
        }
    }

    private double[] sortedMs() {
        double[] ms = new double[stored];
        for (int i = 0; i < stored; i++) ms[i] = durations[i] / 1_000_000.0;
        Arrays.sort(ms);
        return ms;
    }

    private String shortLine() {
        if (stored == 0) return "…";
        double[] ms = sortedMs();
        double sum = 0;
        int janky = 0;
        for (double v : ms) {
            sum += v;
            if (v > GlassTokens.JANK_MS) janky++;
        }
        return String.format(Locale.US,
                "avg %.1f ms · p95 %.1f · p99 %.1f · jank %.1f%% · n=%d",
                sum / ms.length, percentile(ms, 0.95), percentile(ms, 0.99),
                100.0 * janky / ms.length, frames);
    }

    /** Full copyable summary for the spike report. */
    public String summary(String deviceLine, String tierLine) {
        double[] ms = sortedMs();
        double sum = 0;
        int janky = 0;
        for (double v : ms) {
            sum += v;
            if (v > GlassTokens.JANK_MS) janky++;
        }
        return deviceLine + "\n" + tierLine + "\n"
                + String.format(Locale.US,
                        "frames=%d avg=%.2fms p50=%.2f p95=%.2f p99=%.2f jank>16.7ms=%.2f%%\n"
                        + "blur=%.1fdp saturation=%.2f magnify=%.2f",
                        frames, ms.length == 0 ? 0 : sum / ms.length,
                        percentile(ms, 0.50), percentile(ms, 0.95), percentile(ms, 0.99),
                        ms.length == 0 ? 0 : 100.0 * janky / ms.length,
                        (double) GlassTokens.BLUR_RADIUS_DP, (double) GlassTokens.SATURATION,
                        (double) GlassTokens.REFRACT_MAGNIFY);
    }

    private static double percentile(double[] sorted, double q) {
        if (sorted.length == 0) return 0;
        int i = (int) Math.ceil(q * sorted.length) - 1;
        return sorted[Math.max(0, Math.min(sorted.length - 1, i))];
    }
}
