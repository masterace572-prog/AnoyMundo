package com.xlox.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.animation.PathInterpolator;
import android.widget.Switch;

import androidx.core.content.ContextCompat;
import com.xlox.R;

/** The 56dp parent owns touch and accessibility. Draw the 41 by 24dp control
 * in its own bounds so platform thumb padding never clips either end. */
public final class AppearanceSwitch extends Switch {
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArgbEvaluator tint = new ArgbEvaluator();
    private final int trackOff, trackOn, thumbOff, thumbOn, borderOff;
    private final float strokeWidth;
    private float position;
    private ValueAnimator motion;

    public AppearanceSwitch(Context context, AttributeSet attrs) {
        super(context, attrs);
        trackOff = ContextCompat.getColor(context, R.color.surface_well);
        trackOn = ContextCompat.getColor(context, R.color.accent);
        thumbOff = ContextCompat.getColor(context, R.color.action_light);
        thumbOn = ContextCompat.getColor(context, R.color.action_light_text);
        borderOff = ContextCompat.getColor(context, R.color.field_line);
        strokeWidth = context.getResources().getDisplayMetrics().density * 1.1f;
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(strokeWidth);
        position = isChecked() ? 1f : 0f;
    }

    @Override public void setChecked(boolean value) {
        super.setChecked(value);
        float end = isChecked() ? 1f : 0f;
        if (motion != null) motion.cancel();
        if (!isLaidOut() || !isShown() || position == end || Ui.reducedMotion(getContext())) {
            position = end;
            invalidate();
            return;
        }
        motion = ValueAnimator.ofFloat(position, end);
        motion.setDuration(180L);
        motion.setInterpolator(EASE);
        motion.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        motion.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        float half = getHeight() * 0.5f;
        float inset = strokeWidth * 0.5f;
        float t = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? 1f - position : position;
        paint.setColor((int) tint.evaluate(position, trackOff, trackOn));
        canvas.drawRoundRect(0f, 0f, getWidth(), getHeight(), half, half, paint);
        strokePaint.setColor((int) tint.evaluate(position, borderOff, trackOn));
        canvas.drawRoundRect(inset, inset, getWidth() - inset, getHeight() - inset, half - inset, half - inset, strokePaint);
        paint.setColor((int) tint.evaluate(position, thumbOff, thumbOn));
        float radius = half * (0.68f + 0.07f * position);
        canvas.drawCircle(half + (getWidth() - getHeight()) * t, half, radius, paint);
    }

    @Override protected void onDetachedFromWindow() {
        if (motion != null) motion.cancel();
        position = isChecked() ? 1f : 0f;
        super.onDetachedFromWindow();
    }
}
