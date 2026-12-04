package com.xlox.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the supported BGMI version from the SAME verified library manifest
 * request as Downtwo. No duplicate HTTP request on every new home screen. The
 * last good answer remains available offline. An installed BGMI that does not
 * match this version is REFUSED at Launch; a missing/unknown value never blocks.
 */
public final class GameSupport {

    private static final String PREFS = "anoy_game_support";
    private static final String KEY_VERSION = "supported_version";

    private GameSupport() {
    }

    /** Last known supported BGMI version ("" when none is set or never fetched). */
    public static String cached(Context context) {
        return prefs(context).getString(KEY_VERSION, "");
    }

    /** Called only after a successful, valid library manifest response. */
    static void remember(Context context, String version) {
        String value = version == null ? "" : version.trim();
        if (!value.isEmpty() && !value.matches("^\\d{1,4}(\\.\\d{1,6}){0,3}$")) value = "";
        prefs(context).edit().putString(KEY_VERSION, value).apply();
    }

    /**
     * True when the installed BGMI is accepted by the panel's supported version,
     * comparing number by number only as far as the panel's value goes:
     * supported "4.7" accepts 4.7.1; supported "4.7.0" does not. Any mismatch,
     * older or newer, refuses Launch. Empty/unknown values never block.
     */
    public static boolean matches(String installed, String supported) {
        if (supported == null || supported.trim().isEmpty()) return true;
        if (installed == null || installed.trim().isEmpty()) return true;
        String[] have = installed.trim().split("\\.");
        String[] want = supported.trim().split("\\.");
        for (int i = 0; i < want.length; i++) {
            long a = i < have.length ? number(have[i]) : 0L;
            long b = number(want[i]);
            if (a < 0 || b < 0) return true; // not a number: never block by mistake
            if (a != b) return false;
        }
        return true;
    }

    /** Leading digits of a version part ("0-beta" -> 0), or -1. */
    private static long number(String part) {
        int end = 0;
        while (end < part.length() && end < 9 && Character.isDigit(part.charAt(end))) end++;
        if (end == 0) return -1L;
        return Long.parseLong(part.substring(0, end));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
