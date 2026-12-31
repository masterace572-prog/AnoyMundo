// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine.nativebridge;

import com.featurestic.mundo.core.MundoEngine;
import com.featurestic.mundo.engine.PackageState;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Java side of the native engine bridge.
 *
 * <p>The native library ({@code libmoot.so}) registers the four
 * {@code native} entry points below on this class during {@code JNI_OnLoad}
 * and calls the static callback methods when the JVM file/Binder hooks need
 * a guest path or identity resolution.</p>
 */
public final class NativeCore {

    private static volatile String sHostPackage = "";
    private static volatile String sGuestPackage = "";
    private static volatile String sDataDir = "";
    private static volatile String sObbDir = "";
    private static volatile String sExternalRoot = "";

    private NativeCore() {
    }

    /** The host-owned root that replaces Environment.getExternalStorageDirectory(). */
    public static void setExternalStorageRoot(String root) {
        sExternalRoot = root != null ? root : "";
    }

    public static String getExternalStorageRoot() {
        if (!sExternalRoot.isEmpty()) {
            return sExternalRoot;
        }
        return "";
    }

    // Registered by native JNI_OnLoad (provided by BoxCore.cpp).
    public static native void init(int apiLevel);

    public static native void enableIO();

    public static native void addIORule(String targetPath, String relocatePath);

    public static native void hideXposed();

    /**
     * Called by native {@code MundoNative.nativeInit(...)} with the current
     * host/guest identity and sandbox directories.
     */
    public static void setContext(String hostPackage, String guestPackage,
                                  String dataDir, String obbDir) {
        sHostPackage = hostPackage != null ? hostPackage : "";
        sGuestPackage = guestPackage != null ? guestPackage : "";
        sDataDir = dataDir != null ? dataDir : "";
        sObbDir = obbDir != null ? obbDir : "";
    }

    /** Host-engine threads (OBB auto-copy, Clear Data) set this on their own
     *  thread so their real shared-storage IO is never redirected to the guest
     *  sandbox. Guest threads never set it. */
    private static final ThreadLocal<Boolean> sBypassRedirect = new ThreadLocal<Boolean>();

    public static void setBypassRedirect(boolean bypass) {
        if (bypass) {
            sBypassRedirect.set(Boolean.TRUE);
        } else {
            sBypassRedirect.remove();
        }
    }

    public static boolean isBypassRedirect() {
        return Boolean.TRUE.equals(sBypassRedirect.get());
    }

    /** Callback for the hooked {@code Binder.getCallingUid()}. */
    public static int getCallingUid(int originalUid) {
        return originalUid;
    }

    /**
     * Callback for the hooked {@code java.io.UnixFileSystem} methods. Redirects
     * the guest's internal/external data paths into the host-side sandbox.
     */
    // Resolved redirect results, cached because the native hooks call
    // redirectPath for every hooked UnixFileSystem operation (exists,
    // length, canonical path, ...). Without the cache, OBB/data paths paid
    // string building + Files.exists syscalls on every poll — visible as
    // load stutter. Bounded: cleared wholesale past the cap.
    private static final ConcurrentHashMap<String, String> sRedirectCache =
            new ConcurrentHashMap<>();

    /** File-based debug log (this device's logd drops the app's logs). */
    public static void debugLog(String msg) {
        setBypassRedirect(true);
        try {
            FileWriter w = new FileWriter(
                    new File("/storage/emulated/0/SdCard/mundo_debug.log"), true);
            try {
                w.write(msg + "\n");
            } finally {
                w.close();
            }
        } catch (Throwable ignored) {
        } finally {
            setBypassRedirect(false);
        }
    }

    public static String redirectPath(String path) {
        if (path == null || path.isEmpty() || isBypassRedirect()) {
            return path;
        }
        // Fast path: identical polls of the same path are the common case
        // while a game streams assets; serve them without string building
        // or filesystem stats.
        String cached = sRedirectCache.get(path);
        if (cached != null) {
            return cached;
        }
        String host = !sHostPackage.isEmpty() ? sHostPackage : PackageState.hostPackage;
        String guest = !sGuestPackage.isEmpty() ? sGuestPackage : PackageState.guestPackage;
        if (guest.isEmpty() || guest.equals(host)) {
            return path;
        }
        String internal = redirectInternalPath(path, guest);
        if (internal != null) {
            cacheRedirect(path, internal);
            return internal;
        }
        String external = redirectExternalPath(path, guest);
        if (external != null) {
            cacheRedirect(path, external);
            return external;
        }
        return path;
    }

    private static void cacheRedirect(String path, String mapped) {
        if (sRedirectCache.size() > 8192) {
            sRedirectCache.clear();
        }
        sRedirectCache.put(path, mapped);
    }

    /** Callback for hooked {@code UnixFileSystem} methods that take a File. */
    public static File redirectPath(File file) {
        if (file == null) {
            return null;
        }
        String original = file.getPath();
        String mapped = redirectPath(original);
        if (mapped == null || mapped.equals(original)) {
            return file;
        }
        return new File(mapped);
    }

    /** Reserved for the class-loader compatibility path; no empty dex is needed. */
    public static long[] loadEmptyDex() {
        return new long[0];
    }

    private static String dataDirFor(String guest) {
        if (!sDataDir.isEmpty()) {
            return sDataDir;
        }
        try {
            File dir = MundoEngine.obtainAppDataDir(guest, PackageState.guestUserId);
            return dir != null ? dir.getAbsolutePath() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String redirectInternalPath(String path, String guest) {
        if (!path.startsWith("/data/")) {
            return null;
        }
        String dataDir = dataDirFor(guest);
        if (dataDir.isEmpty()) {
            return null;
        }
        String dataPrefix = "/data/data/" + guest;
        if (isSameOrChild(path, dataPrefix)) {
            return dataDir + path.substring(dataPrefix.length());
        }
        String[] userRoots = {"/data/user/", "/data/user_de/"};
        for (String root : userRoots) {
            if (!path.startsWith(root)) {
                continue;
            }
            int slash = path.indexOf('/', root.length());
            if (slash <= root.length()) {
                continue;
            }
            String remainder = path.substring(slash + 1);
            if (isSameOrChild(remainder, guest)) {
                return dataDir + remainder.substring(guest.length());
            }
        }
        return null;
    }

    private static String redirectExternalPath(String path, String guest) {
        if (path.indexOf("/Android/") < 0) {
            return null;
        }
        String obbDefault = "/storage/emulated/0/Android/obb/" + guest;
        String obbSd = "/sdcard/Android/obb/" + guest;
        String obbSdCard = !sExternalRoot.isEmpty()
                ? sExternalRoot + "/Android/obb/" + guest : null;
        if (!sObbDir.isEmpty()) {
            String matchedPrefix = null;
            if (isSameOrChild(path, obbDefault)) {
                matchedPrefix = obbDefault;
            } else if (isSameOrChild(path, obbSd)) {
                matchedPrefix = obbSd;
            } else if (obbSdCard != null && isSameOrChild(path, obbSdCard)) {
                matchedPrefix = obbSdCard;
            }
            if (matchedPrefix != null && !sObbDir.equals(matchedPrefix)) {
                String mapped = sObbDir + path.substring(matchedPrefix.length());
                // Files.exists goes through the unhooked stat layer, so this
                // cannot recurse into redirectPath.
                if (Files.exists(Paths.get(mapped))) {
                    return mapped;
                }
                // While the one-time OBB auto-copy into the counted host OBB
                // dir is running, fall back to the legacy SdCard OBB file.
                if (obbSdCard != null) {
                    String legacy = obbSdCard + path.substring(matchedPrefix.length());
                    if (!legacy.equals(mapped) && Files.exists(Paths.get(legacy))) {
                        return legacy;
                    }
                }
                return mapped;
            }
        }
        try {
            File configured = MundoEngine.obtainAppExternalStorageDir(guest, PackageState.guestUserId);
            if (configured == null) {
                return null;
            }
            String externalDir = configured.getAbsolutePath();
            String dataDefault = "/storage/emulated/0/Android/data/" + guest;
            if (externalDir.isEmpty() || externalDir.equals(dataDefault)) {
                return null;
            }
            if (isSameOrChild(path, dataDefault)) {
                return externalDir + path.substring(dataDefault.length());
            }
            String dataSd = "/sdcard/Android/data/" + guest;
            if (isSameOrChild(path, dataSd)) {
                return externalDir + path.substring(dataSd.length());
            }
            if (!sExternalRoot.isEmpty()) {
                String dataSdCard = sExternalRoot + "/Android/data/" + guest;
                if (isSameOrChild(path, dataSdCard)
                        && !externalDir.equals(dataSdCard)) {
                    return externalDir + path.substring(dataSdCard.length());
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isSameOrChild(String path, String prefix) {
        return path.equals(prefix)
                || (path.startsWith(prefix) && path.length() > prefix.length()
                && path.charAt(prefix.length()) == '/');
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
