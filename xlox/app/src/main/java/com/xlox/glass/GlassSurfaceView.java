package com.xlox.glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.core.content.ContextCompat;

import com.xlox.R;

/**
 * Base glass surface: samples the shared {@link GlassContentLayer} live and
 * renders blur + vibrancy + refraction (tier permitting), an adaptive tint,
 * a specular rim lit from the top-left, an inner bottom shade and the system
 * elevation shadow. Position mapping uses screen coordinates, so a surface
 * works from any nesting depth as long as it lives in the same window as the
 * content layer it samples.
 *
 * Tier behaviour: LENS/BLUR sample on the GPU and clear any background
 * drawable; SOLID never samples — if the view has a background drawable it is
 * left alone (the classic look), otherwise the translucent fallback fill +
 * border are drawn.
 */
public abstract class GlassSurfaceView extends View {

    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path pillPath = new Path();
    private final RectF pillRect = new RectF();
    private final int[] selfLocation = new int[2];
    private final int[] layerLocation = new int[2];

    protected float density;
    private GlassContentLayer contentLayer;
    private GpuGlassEngine engine;
    private int tier = GlassCapability.TIER_SOLID;

    protected GlassSurfaceView(Context context) {
        super(context);
        init(context);
    }

    protected GlassSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        density = getResources().getDisplayMetrics().density;
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(GlassTokens.RIM_WIDTH_DP * density);
        fallbackStroke.setStyle(Paint.Style.STROKE);
        fallbackStroke.setStrokeWidth(GlassTokens.RIM_WIDTH_DP * density);
        tintPaint.setColor(ContextCompat.getColor(context, R.color.glass_tint));
        shadePaint.setColor(ContextCompat.getColor(context, R.color.glass_edge_shade));
        fallbackFill.setColor(ContextCompat.getColor(context, R.color.glass_fallback_fill));
        fallbackStroke.setColor(ContextCompat.getColor(context, R.color.glass_fallback_stroke));
        setClipToOutline(true);
        setElevation(GlassTokens.SHADOW_ELEVATION_DP * density);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        cornerRadiusPx());
            }
        });
    }

    /** Corner shape of this surface; subclasses may override (nav uses a stadium). */
    protected float cornerRadiusPx() {
        return GlassTokens.LENS_CORNER_DP * density;
    }

    /** Attaches to the shared content layer and arms the tier. */
    public void attach(GlassContentLayer layer, int newTier) {
        contentLayer = layer;
        tier = newTier;
        engine = null;
        if (GlassCapability.samplesBackdrop(tier) && Build.VERSION.SDK_INT >= 31) {
            float radius = Math.min(GlassTokens.BLUR_RADIUS_DP * density,
                    GlassTokens.BLUR_RADIUS_MAX_PX);
            engine = new GpuGlassEngine(tier == GlassCapability.TIER_LENS,
                    radius, GlassTokens.SATURATION);
            // Glass replaces whatever flat decoration the fallback used.
            setBackground(null);
        }
        invalidate();
    }

    /** Called by the content layer every time it re-records (scroll, etc.). */
    public void onContentChanged() {
        if (engine != null) invalidate();
    }

    protected int currentTier() {
        return tier;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        pillRect.set(0, 0, w, h);
        pillPath.reset();
        pillPath.addRoundRect(pillRect, cornerRadiusPx(), cornerRadiusPx(), Path.Direction.CW);
        rimPaint.setShader(new LinearGradient(0, 0, w * 0.75f, h,
                new int[]{
                        ContextCompat.getColor(getContext(), R.color.glass_rim_bright),
                        ContextCompat.getColor(getContext(), R.color.glass_rim_mid),
                        ContextCompat.getColor(getContext(), R.color.glass_rim_soft)},
                new float[]{0f, 0.42f, 1f},
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        boolean sampled = false;
        if (Build.VERSION.SDK_INT >= 31 && engine != null && contentLayer != null
                && contentLayer.recordedNode() != null) {
            getLocationOnScreen(selfLocation);
            contentLayer.getLocationOnScreen(layerLocation);
            canvas.save();
            canvas.clipPath(pillPath);
            engine.render(canvas, contentLayer.recordedNode(),
                    selfLocation[0] - layerLocation[0], selfLocation[1] - layerLocation[1], w, h);
            // Adaptive tint above the sampled content keeps labels readable.
            canvas.drawPath(pillPath, tintPaint);
            canvas.restore();
            sampled = true;
        }
        if (!sampled) {
            if (getBackground() == null) {
                canvas.drawPath(pillPath, fallbackFill);
                canvas.drawPath(pillPath, fallbackStroke);
            }
        } else {
            // Inner bottom shade + specular rim on top of the glass.
            canvas.save();
            canvas.clipPath(pillPath);
            canvas.drawRect(0, h - GlassTokens.INNER_SHADE_WIDTH_DP * density * 2f,
                    w, h, shadePaint);
            canvas.restore();
            canvas.drawPath(pillPath, rimPaint);
        }
    }
}
