// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.content.Context;
import android.content.pm.PackageManager;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Resolves and validates the default supported guest package names. */
public final class GamePackageResolver {

    public static final String DEFAULT_GAME = "com.pubg.imobile";
    public static final String[] PREFERRED_GAMES = {
            "com.pubg.imobile",
            "com.krafton.bgmilite",
            "com.tencent.ig",
            "com.pubg.krmobile",
            "com.vng.pubgmobile",
            "com.rekoo.pubgm"
    };

    private GamePackageResolver() {
    }

    public static boolean isSupported(String packageName) {
        if (packageName == null) {
            return false;
        }
        String pkg = packageName.trim();
        for (String candidate : PREFERRED_GAMES) {
            if (candidate.equalsIgnoreCase(pkg)) {
                return true;
            }
        }
        return false;
    }

    public static boolean matchesAlias(String alias) {
        if (alias == null) {
            return false;
        }
        String value = alias.trim().toLowerCase();
        return "bgmi".equals(value) || "pubg".equals(value) || "pubgm".equals(value)
                || "*".equals(value) || "any".equals(value) || isSupported(value);
    }

    public static String resolve(Context context) {
        if (context == null) {
            return DEFAULT_GAME;
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return DEFAULT_GAME;
            }
            for (String pkg : PREFERRED_GAMES) {
                try {
                    pm.getPackageInfo(pkg, 0);
                    return pkg;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_GAME;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
