package com.xlox;

/** Describe the evidence from the previous session check, never infer an outage. */
final class PanelState {
    private PanelState() {}

    @androidx.annotation.ColorRes
    static int homeColour(String value) {
        String word = value == null ? "" : value.trim();
        if ("safe".equalsIgnoreCase(word)) return R.color.home_safe;
        if ("unsafe".equalsIgnoreCase(word) || "not safe".equalsIgnoreCase(word)) {
            return R.color.home_unsafe;
        }
        return R.color.text_secondary;
    }

    @androidx.annotation.StringRes
    static int label(boolean online, boolean checking, boolean stale, long reply, long now, long maxAge) {
        if (!online) return R.string.panel_offline;
        if (checking) return R.string.panel_verifying;
        if (stale) return R.string.panel_unknown;
        if (reply < 0 || now < reply) return R.string.panel_no_check;
        return now - reply < maxAge
                ? R.string.panel_recent : R.string.panel_old_check;
    }
}
