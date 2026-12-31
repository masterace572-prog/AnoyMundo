package com.xlox.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View.MeasureSpec;
import android.widget.LinearLayout;

/** Measure the two words together. Only the decorative lockup scales to fit. */
public final class BrandLine extends LinearLayout {
    public BrandLine(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), heightSpec);
        int natural = getMeasuredWidth();
        int available = MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED
                ? natural : MeasureSpec.getSize(widthSpec);
        float scale = natural > available ? (float) available / natural : 1f;
        // The parent centres this row and does not clip children.
        setScaleX(scale);
        setScaleY(scale);
    }
}
