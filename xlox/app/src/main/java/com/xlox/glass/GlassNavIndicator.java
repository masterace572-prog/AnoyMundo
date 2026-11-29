package com.xlox.glass;

import android.content.Context;
import android.util.AttributeSet;

import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;

/**
 * The bottom-navigation selection indicator as a glass lens (Stage 2).
 *
 * Resting it is a stadium-shaped glass pill over the selected tab. On press
 * it springs up into a larger lozenge that overshoots the track; while the
 * capsule is dragged it stretches horizontally with the finger velocity.
 * Release springs it back. Springs are real SpringAnimations — interruptible
 * mid-flight — and collapse to instant state changes under reduced motion.
 *
 * Position (translationX) is owned by CapsuleNavigation, exactly as before;
 * this class only owns scale/look. On SOLID tier the layout's background
 * drawable stays and the view draws nothing extra — the pre-glass look.
 */
public final class GlassNavIndicator extends GlassSurfaceView {

    private static final FloatPropertyCompat<GlassNavIndicator> EXPAND =
            new FloatPropertyCompat<GlassNavIndicator>("expand") {
                @Override
                public float getValue(GlassNavIndicator view) {
                    return view.expandT;
                }

                @Override
                public void setValue(GlassNavIndicator view, float value) {
                    view.expandT = value;
                    view.applyScales();
                }
            };

    private float expandT;
    private float stretch;
    private SpringAnimation expandSpring;

    public GlassNavIndicator(Context context) {
        super(context);
    }

    public GlassNavIndicator(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected float cornerRadiusPx() {
        return getHeight() / 2f;
    }

    /** Press-to-expand: true grows the lozenge, false springs it back. */
    public void setExpanded(boolean expanded) {
        float target = expanded ? 1f : 0f;
        if (GlassMotion.reducedMotion(getContext())) {
            cancelSpring();
            expandT = target;
            applyScales();
            return;
        }
        if (expandSpring != null && expandT == target) return;
        cancelSpring();
        expandSpring = new SpringAnimation(this, EXPAND, target);
        expandSpring.getSpring()
                .setStiffness(GlassTokens.SPRING_STIFFNESS)
                .setDampingRatio(GlassTokens.SPRING_DAMPING);
        expandSpring.start();
    }

    /** Finger-coupled horizontal stretch during a capsule drag: 0..1. */
    public void setStretch(float value) {
        float clamped = Math.max(0f, Math.min(1f, value));
        if (clamped == stretch) return;
        stretch = clamped;
        applyScales();
    }

    private void applyScales() {
        float sx = 1f + (GlassTokens.NAV_EXPAND_X - 1f) * expandT
                + GlassTokens.NAV_STRETCH_MAX * stretch;
        float sy = 1f + (GlassTokens.NAV_EXPAND_Y - 1f) * expandT;
        setPivotX(getWidth() / 2f);
        setPivotY(getHeight() / 2f);
        setScaleX(sx);
        setScaleY(sy);
    }

    private void cancelSpring() {
        if (expandSpring != null) {
            expandSpring.cancel();
            expandSpring = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelSpring();
        super.onDetachedFromWindow();
    }
}
