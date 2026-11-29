package com.xlox.glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.xlox.R;

/**
 * The Home light-well: a tall, dithered, ease-out vertical gradient that is
 * fully transparent at the top and peaks at the bottom edge. The eased ramp
 * means there is no perceptible "start" line (the Stage 2 fixed drawable had
 * a visible top edge); dithering prevents banding on the near-black range.
 * Purely decorative — it exists so the floating glass has something to
 * refract on the flat black page.
 */
public final class GlowView extends View {

    /** Six eased stops: slow start, strong finish (smoothstep-sampled). */
    private static final float[] STOPS = {0f, 0.35f, 0.55f, 0.72f, 0.86f, 1f};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private int baseColor;

    public GlowView(Context context) {
        super(context);
        init(context);
    }

    public GlowView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        baseColor = ContextCompat.getColor(context, R.color.glow_accent);
        paint.setDither(true);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int[] colors = new int[STOPS.length];
        int baseAlpha = (baseColor >>> 24) & 0xFF;
        for (int i = 0; i < STOPS.length; i++) {
            float t = STOPS[i] * STOPS[i] * (3f - 2f * STOPS[i]);
            colors[i] = ColorUtils.setAlphaComponent(baseColor, Math.round(baseAlpha * t));
        }
        paint.setShader(new LinearGradient(0, 0, 0, h, colors, STOPS, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
    }
}
