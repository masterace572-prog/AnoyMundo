// reverse by :- ZervexTeam Baap Of Featurestic xhut
package net_62v.external;

import com.featurestic.mundo.core.MundoEngine;

import java.io.File;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Public facade for sandbox storage paths. */
public final class MetaStorageManager {

    private MetaStorageManager() {
    }

    public static File obtainAppDataDir(String packageName, String userId) {
        int user;
        try {
            user = Integer.parseInt(userId);
        } catch (Throwable ignored) {
            user = 0;
        }
        return MundoEngine.obtainAppDataDir(packageName, user);
    }

    public static File obtainAppDataDir(String packageName, int userId) {
        return MundoEngine.obtainAppDataDir(packageName, userId);
    }

    public static String obtainAppExternalStorageDir(String packageName) {
        return MundoEngine.obtainAppExternalStorageDir(packageName, 0).getAbsolutePath();
    }

    public static void setExternalRootDirectory(String path) {
        MundoEngine.setExternalRootDirectory(path);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
