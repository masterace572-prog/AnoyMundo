// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.content.Context;
import android.content.ContextWrapper;

import com.featurestic.mundo.core.MundoEngine;

import java.io.File;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Context wrapper that reports host-owned external storage directories to a
 * virtual app.
 *
 * <p>Guest code asks its {@code Context} for external directories, so every
 * guest Activity / Application gets this wrapper to remap requests into the
 * shared SdCard storage root:</p>
 *
 * <pre>
 *   &lt;root&gt;/Android/obb/&lt;guest&gt;   OBB directory
 *   &lt;root&gt;/Android/data/&lt;guest&gt;  external files/cache root
 * </pre>
 */
public final class VirtualStorageContext extends ContextWrapper {

    // Ensured directories are computed once per wrapper (the guest
    // Application context is a single process-lifetime instance); repeat
    // getExternalFilesDir/getObbDir calls skip exists() stats and File
    // construction entirely.
    private volatile File cachedObbDir;
    private volatile File cachedExternalCacheDir;
    private volatile File cachedExternalMediaDir;
    private final java.util.concurrent.ConcurrentHashMap<String, File> cachedExternalFiles =
            new java.util.concurrent.ConcurrentHashMap<>();

    public VirtualStorageContext(Context base) {
        super(base);
    }

    /** Returns the first non-wrapper context in the chain. */
    public static Context unwrap(Context context) {
        while (context instanceof VirtualStorageContext) {
            Context next = ((VirtualStorageContext) context).getBaseContext();
            if (next == null || next == context) {
                break;
            }
            context = next;
        }
        return context;
    }

    private static String guestPackage() {
        String pkg = PackageState.guestPackage;
        return pkg != null && !pkg.isEmpty() ? pkg : null;
    }

    private static File ensure(File dir) {
        if (dir == null) {
            return null;
        }
        if (dir.exists() || dir.mkdirs() || dir.exists()) {
            return dir;
        }
        return null;
    }

    private static File externalDataRoot() {
        String pkg = guestPackage();
        if (pkg == null) {
            return null;
        }
        return MundoEngine.obtainAppExternalStorageDir(pkg, PackageState.guestUserId);
    }

    @Override
    public File getObbDir() {
        File cached = cachedObbDir;
        if (cached != null) {
            return cached;
        }
        String pkg = guestPackage();
        if (pkg == null) {
            return super.getObbDir();
        }
        File dir = ensure(MundoEngine.obtainAppObbDir(pkg));
        if (dir == null) {
            return super.getObbDir();
        }
        cachedObbDir = dir;
        return dir;
    }

    @Override
    public File[] getObbDirs() {
        File dir = getObbDir();
        return dir != null ? new File[]{dir} : super.getObbDirs();
    }

    @Override
    public File getExternalFilesDir(String type) {
        String key = type != null ? type : "";
        File cached = cachedExternalFiles.get(key);
        if (cached != null) {
            return cached;
        }
        File root = externalDataRoot();
        if (root == null) {
            return super.getExternalFilesDir(type);
        }
        File dir = new File(root, "files");
        if (type != null && !type.isEmpty()) {
            dir = new File(dir, type);
        }
        File ensured = ensure(dir);
        if (ensured == null) {
            return super.getExternalFilesDir(type);
        }
        cachedExternalFiles.put(key, ensured);
        return ensured;
    }

    @Override
    public File[] getExternalFilesDirs(String type) {
        File dir = getExternalFilesDir(type);
        return dir != null ? new File[]{dir} : super.getExternalFilesDirs(type);
    }

    @Override
    public File getExternalCacheDir() {
        File cached = cachedExternalCacheDir;
        if (cached != null) {
            return cached;
        }
        File root = externalDataRoot();
        if (root == null) {
            return super.getExternalCacheDir();
        }
        File ensured = ensure(new File(root, "cache"));
        if (ensured == null) {
            return super.getExternalCacheDir();
        }
        cachedExternalCacheDir = ensured;
        return ensured;
    }

    @Override
    public File[] getExternalCacheDirs() {
        File dir = getExternalCacheDir();
        return dir != null ? new File[]{dir} : super.getExternalCacheDirs();
    }

    @Override
    public File[] getExternalMediaDirs() {
        File cached = cachedExternalMediaDir;
        if (cached != null) {
            return new File[]{cached};
        }
        String pkg = guestPackage();
        File root = externalDataRoot();
        if (pkg == null || root == null) {
            return super.getExternalMediaDirs();
        }
        // root is <root>/Android/data/<guest>; media sits beside data.
        File dataDir = root.getParentFile();
        File androidDir = dataDir != null ? dataDir.getParentFile() : null;
        if (androidDir == null) {
            return super.getExternalMediaDirs();
        }
        File dir = ensure(new File(androidDir, "media/" + pkg));
        if (dir != null) {
            cachedExternalMediaDir = dir;
            return new File[]{dir};
        }
        return super.getExternalMediaDirs();
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
