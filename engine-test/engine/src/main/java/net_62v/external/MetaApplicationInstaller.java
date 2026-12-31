// reverse by :- ZervexTeam Baap Of Featurestic xhut
package net_62v.external;

import com.featurestic.mundo.core.MundoEngine;

import java.io.File;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Public facade for registering/linking APKs into the virtual registry. */
public final class MetaApplicationInstaller {

    private MetaApplicationInstaller() {
    }

    public static int cloneApp(String packageName, String userId) {
        int user;
        try {
            user = Integer.parseInt(userId);
        } catch (Throwable ignored) {
            user = 0;
        }
        return MundoEngine.cloneOrLinkHostApp(packageName, user) ? 0 : -1;
    }

    public static int cloneApp(String packageName) {
        return cloneApp(packageName, "0");
    }

    public static int installAppByPath(String apkPath) {
        return MundoEngine.registerApkPath(apkPath, 0) ? 0 : -1;
    }

    public static int installAppByPathAndMove(String apkPath) {
        int result = installAppByPath(apkPath);
        if (result == 0 && apkPath != null) {
            try {
                new File(apkPath).delete();
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    public static int installAppsByPath(String[] apkPaths) {
        if (apkPaths == null || apkPaths.length == 0) {
            return -1;
        }
        for (String path : apkPaths) {
            if (installAppByPath(path) != 0) {
                return -1;
            }
        }
        return 0;
    }

    public static int installAppsByPathAndMove(String[] apkPaths) {
        if (apkPaths == null || apkPaths.length == 0) {
            return -1;
        }
        for (String path : apkPaths) {
            if (installAppByPathAndMove(path) != 0) {
                return -1;
            }
        }
        return 0;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
