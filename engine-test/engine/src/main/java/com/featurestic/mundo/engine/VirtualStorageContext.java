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
        String pkg = guestPackage();
        if (pkg == null) {
            return super.getObbDir();
        }
        File dir = ensure(MundoEngine.obtainAppObbDir(pkg));
        return dir != null ? dir : super.getObbDir();
    }

    @Override
    public File[] getObbDirs() {
        File dir = getObbDir();
        return dir != null ? new File[]{dir} : super.getObbDirs();
    }

    @Override
    public File getExternalFilesDir(String type) {
        File root = externalDataRoot();
        if (root == null) {
            return super.getExternalFilesDir(type);
        }
        File dir = new File(root, "files");
        if (type != null && !type.isEmpty()) {
            dir = new File(dir, type);
        }
        File ensured = ensure(dir);
        return ensured != null ? ensured : super.getExternalFilesDir(type);
    }

    @Override
    public File[] getExternalFilesDirs(String type) {
        File dir = getExternalFilesDir(type);
        return dir != null ? new File[]{dir} : super.getExternalFilesDirs(type);
    }

    @Override
    public File getExternalCacheDir() {
        File root = externalDataRoot();
        if (root == null) {
            return super.getExternalCacheDir();
        }
        File ensured = ensure(new File(root, "cache"));
        return ensured != null ? ensured : super.getExternalCacheDir();
    }

    @Override
    public File[] getExternalCacheDirs() {
        File dir = getExternalCacheDir();
        return dir != null ? new File[]{dir} : super.getExternalCacheDirs();
    }

    @Override
    public File[] getExternalMediaDirs() {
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
        return dir != null ? new File[]{dir} : super.getExternalMediaDirs();
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
