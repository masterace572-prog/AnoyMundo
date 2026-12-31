// reverse by :- ZervexTeam Baap Of Featurestic xhut
package net_62v.external;

import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;

import com.featurestic.mundo.core.MundoEngine;

import java.util.ArrayList;
import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Public facade for virtual package management. */
public final class MetaPackageManager {

    private MetaPackageManager() {
    }

    private static int parseUser(String userId) {
        try {
            return Integer.parseInt(userId);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static void cleanPackageDataAsUser(String packageName, String userId) {
        MundoEngine.removeAppUserData(packageName, parseUser(userId));
    }

    public static void createEmptyUser(String packageName, String userId) {
        MundoEngine.cloneOrLinkHostApp(packageName, parseUser(userId));
    }

    public static void createEmptyUserById(String packageName, int userId) {
        MundoEngine.cloneOrLinkHostApp(packageName, userId);
    }

    public static void deleteAllAppCache(String packageName) {
        MundoEngine.removeAppUserData(packageName, 0);
    }

    public static List<PackageInfo> getInstalledPackageInfos() {
        Context context = MundoEngine.getHostContext();
        if (context == null) {
            return new ArrayList<>();
        }
        try {
            return context.getPackageManager().getInstalledPackages(0);
        } catch (Throwable ignored) {
            return new ArrayList<>();
        }
    }

    public static int[] getInstalledUserId(String packageName) {
        return new int[]{0};
    }

    public static Intent getLaunchIntent(String packageName) {
        Context context = MundoEngine.getHostContext();
        if (context != null && packageName != null) {
            try {
                return context.getPackageManager().getLaunchIntentForPackage(packageName);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static boolean isInnerAppInstalled(String packageName) {
        if (MundoEngine.isAppInstalled(packageName, 0)) {
            return true;
        }
        Context context = MundoEngine.getHostContext();
        if (context != null && packageName != null) {
            try {
                context.getPackageManager().getPackageInfo(packageName, 0);
                return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public static void uninstallAppFully(String packageName) {
        MundoEngine.removeAppUserData(packageName, 0);
        MundoEngine.unregisterApp(packageName, 0);
    }

    /** Compiled-SDK contract: resolve a component (virtual space first). */
    public static ActivityInfo resolveActivityInfo(ComponentName component) {
        if (component == null) {
            return null;
        }
        Context context = MundoEngine.getHostContext();
        if (context == null) {
            return null;
        }
        try {
            return context.getPackageManager().getActivityInfo(component, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Compiled-SDK contract: resolve an implicit/explicit intent. */
    public static ActivityInfo resolveActivityInfo(Intent intent) {
        if (intent == null) {
            return null;
        }
        Context context = MundoEngine.getHostContext();
        if (context == null) {
            return null;
        }
        try {
            ResolveInfo resolved = context.getPackageManager().resolveActivity(intent, 0);
            return resolved != null ? resolved.activityInfo : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
