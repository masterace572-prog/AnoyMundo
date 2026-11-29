package com.xlox.glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.graphics.Outline;

import androidx.core.content.ContextCompat;

import com.xlox.R;

/**
 * A floating glass surface (the Stage 1 spike lens): a pill that samples the
 * shared content layer live and renders blur + vibrancy + refraction (tier
 * permitting), a specular rim lit from the top-left, an inner bottom shade
 * and a soft ambient shadow. Draggable, so scrolling and dragging both
 * stress the sampling path.
 *
 * The view itself is positioned with translationX/Y in the same coordinate
 * space as the content layer, so sampling is a pure translate.
 *
 * Tiers: LENS/BLUR sample the backdrop on the GPU; SOLID draws the
 * translucent fallback fill + border and nothing else (per the brief).
 */
public final class GlassLensView extends View {

    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path pillPath = new Path();
    private final RectF pillRect = new RectF();
    private final RectF tmpRect = new RectF();

    private GlassContentLayer contentLayer;
    private GpuGlassEngine engine;
    private int tier = GlassCapability.TIER_SOLID;
    private float density;
    private float cornerRadius;

    private float downOffsetX;
    private float downOffsetY;

    public GlassLensView(Context context) {
        super(context);
        init(context);
    }

    public GlassLensView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        density = getResources().getDisplayMetrics().density;
        cornerRadius = GlassTokens.LENS_CORNER_DP * density;
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(GlassTokens.RIM_WIDTH_DP * density);
        fallbackStroke.setStyle(Paint.Style.STROKE);
        fallbackStroke.setStrokeWidth(GlassTokens.RIM_WIDTH_DP * density);
        tintPaint.setColor(ContextCompat.getColor(context, R.color.glass_tint));
        shadePaint.setColor(ContextCompat.getColor(context, R.color.glass_edge_shade));
        fallbackFill.setColor(ContextCompat.getColor(context, R.color.glass_fallback_fill));
        fallbackStroke.setColor(ContextCompat.getColor(context, R.color.glass_fallback_stroke));
        setClipToOutline(true);
        setElevation(GlassTokens.SHADOW_ELEVATION_DP
                * getResources().getDisplayMetrics().density);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        });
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
        }
        invalidate();
    }

    /** Called by the content layer every time it re-records (scroll, etc.). */
    public void onContentChanged() {
        if (engine != null) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        pillRect.set(0, 0, w, h);
        pillPath.reset();
        pillPath.addRoundRect(pillRect, cornerRadius, cornerRadius, Path.Direction.CW);
        // Specular rim: bright at the top-left, fading along the pill.
        rimPaint.setShader(new LinearGradient(0, 0, w * 0.65f, h,
                ContextCompat.getColor(getContext(), R.color.glass_rim_bright),
                ContextCompat.getColor(getContext(), R.color.glass_rim_soft),
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        boolean sampled = false;
        if (Build.VERSION.SDK_INT >= 31 && engine != null
                && contentLayer != null && contentLayer.recordedNode() != null) {
            canvas.save();
            canvas.clipPath(pillPath);
            engine.render(canvas, contentLayer.recordedNode(),
                    lensLeftInContent(), lensTopInContent(), w, h);
            // Adaptive tint above the sampled content keeps text readable.
            canvas.drawPath(pillPath, tintPaint);
            canvas.restore();
            sampled = true;
        }
        if (!sampled) {
            canvas.drawPath(pillPath, fallbackFill);
            canvas.drawPath(pillPath, fallbackStroke);
        } else {
            // Inner bottom shade + specular rim on top of the glass.
            tmpRect.set(pillRect);
            float inset = GlassTokens.INNER_SHADE_WIDTH_DP * density * 0.5f;
            tmpRect.inset(inset, inset);
            canvas.save();
            canvas.clipPath(pillPath);
            canvas.drawRect(0, h - GlassTokens.INNER_SHADE_WIDTH_DP * density * 2f, w, h, shadePaint);
            canvas.restore();
            canvas.drawPath(pillPath, rimPaint);
        }
    }

    private float lensLeftInContent() {
        return getX();
    }

    private float lensTopInContent() {
        return getY();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downOffsetX = event.getX();
                downOffsetY = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                View parent = (View) getParent();
                float nx = getX() + event.getX() - downOffsetX;
                float ny = getY() + event.getY() - downOffsetY;
                float maxX = Math.max(0, parent.getWidth() - getWidth());
                float maxY = Math.max(0, parent.getHeight() - getHeight());
                setX(Math.min(maxX, Math.max(0, nx)));
                setY(Math.min(maxY, Math.max(0, ny)));
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
