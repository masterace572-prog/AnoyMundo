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
        // Compiled-SDK contract as used by the loader: returns the external
        // storage ROOT (the app appends "/Android/obb/<pkg>" itself). The
        // extracted engine's facade returns the guest data dir
        // ("<root>/Android/data/<pkg>"), so strip that suffix back off —
        // root + "/Android/obb/<pkg>" then matches MundoEngine.obtainAppObbDir.
        String dataDir = MundoEngine.obtainAppExternalStorageDir(packageName, 0).getAbsolutePath();
        String suffix = "/Android/data/" + packageName;
        if (dataDir.endsWith(suffix)) {
            return dataDir.substring(0, dataDir.length() - suffix.length());
        }
        return dataDir;
    }

    public static void setExternalRootDirectory(String path) {
        MundoEngine.setExternalRootDirectory(path);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
