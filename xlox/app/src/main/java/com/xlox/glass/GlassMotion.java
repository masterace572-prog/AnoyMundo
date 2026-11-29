package com.xlox.glass;

import android.content.Context;
import android.provider.Settings;

/** Mirrors Ui.reducedMotion without coupling the glass package to the ui package. */
final class GlassMotion {

    private GlassMotion() {
    }

    static boolean reducedMotion(Context context) {
        return Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
    }
}
