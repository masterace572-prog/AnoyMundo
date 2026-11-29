package com.xlox.glass;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * Stage 1 spike lens: a GlassSurfaceView that can be dragged around to stress
 * the live-sampling path. All rendering lives in the base class.
 */
public final class GlassLensView extends GlassSurfaceView {

    private float downOffsetX;
    private float downOffsetY;

    public GlassLensView(Context context) {
        super(context);
    }

    public GlassLensView(Context context, AttributeSet attrs) {
        super(context, attrs);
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
