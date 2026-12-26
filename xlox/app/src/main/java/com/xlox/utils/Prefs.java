package com.xlox.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/** Tiny wrapper around the "settings" preferences file (kept for existing installs). */
public class Prefs {
    /** Appearance preferences (Settings > Appearance). */
    public static final String KEY_THEME = "theme";
    public static final String KEY_TEXT_SCALE = "text_scale";
    public static final String THEME_DARK = "dark";
    public static final String TEXT_DEFAULT = "default";
    public static final String TEXT_LARGE = "large";
    /** "Large" multiplies the system font scale by this much. */
    public static final float LARGE_FACTOR = 1.15f;

    private final SharedPreferences sp;

    public Prefs(Context context) {
        sp = context.getApplicationContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    public String getSt(String key, String fallback) {
        try {
            return sp.getString(key, fallback);
        } catch (ClassCastException e) {
            return fallback;
        }
    }

    public void setSt(String key, String value) {
        sp.edit().putString(key, value).apply();
    }

    public long getLong(String key, long fallback) {
        try {
            return sp.getLong(key, fallback);
        } catch (ClassCastException e) {
            return fallback;
        }
    }

    public void setLong(String key, long value) {
        sp.edit().putLong(key, value).apply();
    }

    public void remove(String key) {
        sp.edit().remove(key).apply();
    }

    public boolean getBool(String key, boolean fallback) {
        return sp.getBoolean(key, fallback);
    }

    /**
     * Applies the Text size preference to a context: "Large" multiplies the
     * system font scale by {@link #LARGE_FACTOR} (capped at 2.0 so a layout can
     * never be pushed past the size the QA already exercises).
     */
    public static Context fontScaled(Context base) {
        String scale = new Prefs(base).getSt(KEY_TEXT_SCALE, TEXT_DEFAULT);
        if (!TEXT_LARGE.equals(scale)) return base;
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.fontScale = Math.min(config.fontScale * LARGE_FACTOR, 2.0f);
        return base.createConfigurationContext(config);
    }

    public void setBool(String key, boolean value) {
        sp.edit().putBoolean(key, value).apply();
    }
}
