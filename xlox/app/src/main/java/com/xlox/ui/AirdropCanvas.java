package com.xlox.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import androidx.appcompat.content.res.AppCompatResources;

import com.xlox.R;

/** Fixed-density decorative artwork. The parent supplies the matte base.
 * One reusable tile, only while visible. Page transitions do not move it. */
public final class AirdropCanvas extends View {
    private final Paint ink = new Paint(Paint.FILTER_BITMAP_FLAG);

    public AirdropCanvas(Context context, AttributeSet attrs) {
        super(context, attrs);
        ink.setAlpha(42); // Calm precision grid (~14% effective with layer alpha 0.85).
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateTile();
    }

    @Override protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        if (ink != null && isAttachedToWindow()) updateTile();
    }

    @Override protected void onDetachedFromWindow() {
        ink.setShader(null);
        super.onDetachedFromWindow();
    }

    private void updateTile() {
        if (!isShown()) {
            ink.setShader(null);
            return;
        }
        if (ink.getShader() != null) return;
        Drawable vector = AppCompatResources.getDrawable(getContext(), R.drawable.canvas_airdrop);
        if (vector == null) return;
        int w = vector.getIntrinsicWidth();
        int h = vector.getIntrinsicHeight();
        if (w <= 0 || h <= 0) return;
        // Cap raster memory at 744 x 1040 x 4 bytes, independent of display size.
        float rasterScale = Math.min(1f, Math.min(744f / w, 1040f / h));
        int bw = Math.max(1, Math.round(w * rasterScale));
        int bh = Math.max(1, Math.round(h * rasterScale));
        Bitmap tile = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        Drawable local = vector.mutate();
        local.setBounds(0, 0, bw, bh);
        local.draw(new Canvas(tile));
        BitmapShader repeat = new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        Matrix scale = new Matrix();
        scale.setScale((float) w / bw, (float) h / bh);
        repeat.setLocalMatrix(scale);
        ink.setShader(repeat);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (ink.getShader() != null) canvas.drawRect(0, 0, getWidth(), getHeight(), ink);
    }
}
