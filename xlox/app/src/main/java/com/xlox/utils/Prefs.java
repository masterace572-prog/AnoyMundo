package com.xlox.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Tiny wrapper around the "settings" preferences file (kept for existing installs). */
public class Prefs {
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
        try {
            return sp.getBoolean(key, fallback);
        } catch (ClassCastException e) {
            // A preference written by an older/newer build under the same key
            // must not crash a settings screen or crash-state check.
            return fallback;
        }
    }

    public void setBool(String key, boolean value) {
        sp.edit().putBoolean(key, value).apply();
    }
}
