package com.xlox.glass;

import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.xlox.R;

/**
 * Matte glass finish for floating surfaces (all bottom sheets + dialogs).
 *
 * Unlike the nav lens (which samples the content layer itself), sheets and
 * dialogs are separate windows, so the SYSTEM compositor can blur what's
 * behind them for free: FLAG_BLUR_BEHIND + a blur radius, and the sheet's
 * surface becomes the translucent matte skin that lets that blur read.
 *
 * Fallbacks (tier matrix): below API 31, on low-RAM / battery-saver devices,
 * or when the user/developer disabled window blurs, nothing changes — the
 * sheet keeps its opaque surface and stays fully readable.
 */
public final class GlassSheets {

    private GlassSheets() {
    }

    /**
     * Applies the matte finish to a dialog/sheet. Call after setContentView
     * (Ui.sheet does this for every sheet). {@code content} is the sheet root
     * whose flat surface gets swapped for the matte one; pass null for plain
     * dialogs so the window background becomes matte instead.
     */
    public static void matte(Dialog dialog, View content) {
        if (dialog == null || Build.VERSION.SDK_INT < 31) return;
        Context context = dialog.getContext();
        if (!GlassCapability.samplesBackdrop(GlassCapability.tier(context))) return;
        Window window = dialog.getWindow();
        if (window == null) return;
        // The system turns blur off for battery saver / developer settings.
        if (!window.getWindowManager().isCrossWindowBlurEnabled()) return;
        float density = context.getResources().getDisplayMetrics().density;
        int radius = (int) Math.min(
                GlassTokens.SHEET_BLUR_RADIUS_DP * density, GlassTokens.SHEET_BLUR_MAX_PX);
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        // The field is hidden API; the setter is the public API 31 accessor.
        window.getAttributes().setBlurBehindRadius(radius);
        if (content != null) {
            content.setBackgroundResource(R.drawable.bg_sheet_matte);
        } else {
            window.setBackgroundDrawableResource(R.drawable.bg_dialog_matte);
        }
    }
}
