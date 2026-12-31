package com.xlox.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.text.Layout;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

/** Keep the font, baseline, shaping and accessibility of one native word. */
public final class SplashWord extends AppCompatTextView {
    private long time = 1400L;
    private final float rise;

    public SplashWord(Context context, AttributeSet attrs) {
        super(context, attrs);
        rise = Ui.dp(context, 6);
    }

    public void seek(long millis) {
        if (time == millis) return;
        time = millis;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        Layout layout = getLayout();
        if (time >= 1050 || layout == null || layout.getLineCount() != 1
                || !"ANOY".equalsIgnoreCase(getText().toString())) {
            super.onDraw(canvas);
            return;
        }
        for (int i = 0; i < 4; ++i) {
            float t = Math.min(1f, (time - 510L - 60L * i) / 360f);
            if (t <= 0f) continue;
            float rest = (1f - t) * (1f - t) * (1f - t);
            int left = i == 0 ? 0 : Math.round(layout.getPrimaryHorizontal(i)) + getCompoundPaddingLeft();
            int right = i == 3 ? getWidth() : Math.round(layout.getPrimaryHorizontal(i + 1)) + getCompoundPaddingLeft();
            int save = canvas.save();
            canvas.clipRect(left, 0, right, getHeight());
            canvas.saveLayerAlpha(left, 0, right, getHeight(), Math.round(255 * (1f - rest)));
            canvas.translate(0f, rise * rest);
            super.onDraw(canvas);
            canvas.restoreToCount(save);
        }
    }
}
