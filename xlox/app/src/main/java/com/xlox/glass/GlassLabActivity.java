package com.xlox.glass;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.xlox.BuildConfig;
import com.xlox.R;
import com.xlox.ui.Ui;

/**
 * Liquid Glass Lab — the Stage 1 spike screen. One scrolling content layer,
 * one draggable glass lens sampling it live, and a frame-time probe with an
 * on-screen readout plus a copyable summary.
 *
 * Reachable only from Settings in versionName builds containing "glass";
 * production builds never show the entry row.
 */
public final class GlassLabActivity extends AppCompatActivity {

    private static final int ROW_COUNT = 60;

    private GlassContentLayer contentLayer;
    private GlassLensView lens;
    private TextView stats;
    private TextView tierBadge;
    private com.google.android.material.button.MaterialButton copyButton;
    private GlassFrameProbe probe;
    private int tier;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_glass_lab);

        contentLayer = findViewById(R.id.glassContent);
        lens = findViewById(R.id.glassLens);
        stats = findViewById(R.id.glassStats);
        tierBadge = findViewById(R.id.glassTierBadge);
        copyButton = findViewById(R.id.glassCopyStats);
        View root = findViewById(R.id.glassLabRoot);

        Ui.onInsets(root, (bars, bottom, ime) ->
                root.setPadding(bars.left, bars.top, bars.right, bottom));

        tier = GlassCapability.tier(this);
        attachTier();
        contentLayer.setContentListener(lens::onContentChanged);

        sizeLens();
        buildRows();

        findViewById(R.id.glassBack).setOnClickListener(v -> {
            Ui.tap(v);
            finish();
        });
        copyButton.setOnClickListener(v -> copyStats());
        tierBadge.setOnClickListener(v -> cycleTier());

        if (Build.VERSION.SDK_INT >= 24) {
            probe = new GlassFrameProbe();
            probe.start(this, line -> stats.setText(line));
        } else {
            stats.setText(R.string.glass_lab_probe_unavailable);
        }
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 24 && probe != null) probe.stop(this);
        super.onDestroy();
    }

    private void attachTier() {
        boolean sampling = GlassCapability.samplesBackdrop(tier);
        contentLayer.setRecording(sampling);
        lens.attach(contentLayer, tier);
        renderTierBadge();
    }

    private void renderTierBadge() {
        String mode = GlassCapability.debugOverride() == -1 ? "auto" : "forced";
        tierBadge.setText("Tier: " + GlassCapability.tierName(tier) + " (" + mode
                + ", API " + Build.VERSION.SDK_INT + ") — tap to cycle");
    }

    private void cycleTier() {
        Ui.tap(tierBadge);
        GlassCapability.setDebugOverride(GlassCapability.nextDebugTier());
        tier = GlassCapability.tier(this);
        attachTier();
        contentLayer.invalidate();
        lens.invalidate();
    }

    /** The lens geometry comes from GlassTokens, not from the layout file. */
    private void sizeLens() {
        float density = getResources().getDisplayMetrics().density;
        ViewGroup.LayoutParams lp = lens.getLayoutParams();
        lp.width = (int) (GlassTokens.LENS_WIDTH_DP * density + 0.5f);
        lp.height = (int) (GlassTokens.LENS_HEIGHT_DP * density + 0.5f);
        lens.setLayoutParams(lp);
        View root = findViewById(R.id.glassLabRoot);
        root.post(() -> {
            float x = (root.getWidth() - lp.width) / 2f;
            float y = root.getHeight() - lp.height
                    - GlassTokens.LENS_BOTTOM_OFFSET_DP * density;
            lens.setX(Math.max(0, x));
            lens.setY(Math.max(0, y));
        });
    }

    private void copyStats() {
        String device = Build.MANUFACTURER + " " + Build.MODEL
                + " · Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + " · " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")";
        String tierLine = "tier=" + GlassCapability.tierName(tier)
                + (GlassCapability.debugOverride() == -1 ? " (auto)" : " (forced)")
                + " lowRam+powerSave=" + GlassCapability.isLowEnd(this);
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            String body;
            if (Build.VERSION.SDK_INT >= 24 && probe != null) {
                body = probe.summary(device, tierLine);
            } else {
                body = device + "\n" + tierLine + "\nprobe unavailable (API < 24)";
            }
            cm.setPrimaryClip(ClipData.newPlainText("glass-lab", body));
        }
        copyButton.setText(R.string.glass_lab_copied);
        copyButton.postDelayed(() -> copyButton.setText(R.string.glass_lab_copy), 1500);
    }

    /**
     * Builds the demo content in code: vivid swatches and text rows using only
     * palette colours, so refraction and vibrancy are obvious while scrolling.
     */
    private void buildRows() {
        LinearLayout rows = findViewById(R.id.glassRows);
        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (12 * density + 0.5f);
        int[] swatches = {
                R.color.accent, R.color.success, R.color.warning, R.color.danger,
                R.color.surface_3, R.color.notice_icon, R.color.text_secondary};
        // Bright full-width backdrop blocks first: the glass proof screenshot
        // needs saturated colour behind the lens, not just black.
        int[] bright = {R.color.accent, R.color.success, R.color.warning, R.color.danger};
        for (int i = 0; i < bright.length; i++) {
            View block = new View(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (int) (150 * density + 0.5f));
            bp.setMargins(0, 0, 0, pad);
            block.setLayoutParams(bp);
            block.setBackgroundColor(ContextCompat.getColor(this, bright[i]));
            rows.addView(block);
        }
        for (int i = 0; i < ROW_COUNT; i++) {
            LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(0, pad, 0, pad);

            View swatch = new View(this);
            int size = (int) (56 * density + 0.5f);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(size, size);
            swatch.setLayoutParams(sp);
            swatch.setBackgroundColor(ContextCompat.getColor(this,
                    swatches[i % swatches.length]));
            row.addView(swatch);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tp.setMargins(pad * 2, 0, 0, 0);
            texts.setLayoutParams(tp);

            TextView title = new TextView(this);
            title.setText("Refraction row " + (i + 1));
            title.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            title.setTextSize(16);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            texts.addView(title);

            TextView sub = new TextView(this);
            sub.setText("The quick brown fox 0123456789 · glass sample check");
            sub.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            sub.setTextSize(13);
            texts.addView(sub);

            row.addView(texts);
            rows.addView(row);
        }
        ScrollView scroller = findViewById(R.id.glassScroll);
        scroller.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (contentLayer != null) lens.onContentChanged();
        });
    }
}
