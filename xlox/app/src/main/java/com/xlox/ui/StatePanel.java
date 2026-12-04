package com.xlox.ui;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.xlox.R;

/** A retryable full-screen message. The caller owns the operation and its outcome. */
public final class StatePanel {
    private StatePanel() {}

    public static void show(View panel, int title, String reason, int icon, Runnable retry) {
        TextView heading = panel.findViewById(R.id.stateTitle);
        heading.setText(title);
        TextView detail = panel.findViewById(R.id.stateDetail);
        detail.setText(Ui.dropTryAgain(reason));
        detail.setVisibility(reason == null || reason.isEmpty() ? View.GONE : View.VISIBLE);
        ImageView glyph = panel.findViewById(R.id.stateIcon);
        glyph.setImageResource(icon);
        panel.findViewById(R.id.stateRetry).setOnClickListener(v -> retry.run());
        panel.setVisibility(View.VISIBLE);
        if (!Ui.reducedMotion(panel.getContext())) {
            glyph.setAlpha(0f);
            glyph.setTranslationY(Ui.dp(panel.getContext(), 4));
            glyph.animate().alpha(1f).translationY(0f).setDuration(250).setInterpolator(Ui.ENTER).start();
        }
        heading.announceForAccessibility(heading.getText());
    }
}
