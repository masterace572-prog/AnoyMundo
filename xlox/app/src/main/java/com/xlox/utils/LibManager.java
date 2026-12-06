package com.xlox.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.system.Os;
import android.system.OsConstants;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

/**
 * Single source of truth for the downloaded loader library.
 *
 * The old code only checked {@code new File(filesDir, "loader/libbgmi.so").exists()},
 * which is why a broken / empty / nested release was treated as "loaded" while
 * {@link com.xlox.BoxApplication} logged "libbgmi.so NOT FOUND". This helper
 * validates the ELF header, resolves nested ZIP layouts and installs the
 * library at one canonical path shared by the app and the virtual process.
 *
 * Android 15+ can boot with 16 KB memory pages. Every ELF file that is
 * dlopen()'d on such a device needs its PT_LOAD segments aligned to at least
 * the runtime page size. A 4 KB-aligned library is rejected by the linker with
 * "program alignment (4096) cannot be smaller than system page size (16384)".
 * This helper reads the real page size and the real ELF alignment so failures
 * are reported instead of silently looking like "the menu did not show up".
 */
public final class LibManager {

    public static final String TAG = "LibManager";
    public static final String LOAD_TAG = "Load";
    public static final String PREF_NAME = "com.xlox.download";
    public static final String PREF_VERSION_KEY = "version";
    public static final String PREF_LAST_NOTIFIED = "last_notified_version";
    public static final String PREF_SHA_KEY = "sha256";

    public static final String LOADER_DIR_NAME = "loader";
    public static final String STAGING_DIR_NAME = "loader_staging";
    public static final String LIB_NAME = GameTarget.BGMI.libraryName;

    // Java floating mode (2.5.0): the game-side payload the container loads
    // instead of libbgmi.so, and the injector helper. Both arrive inside the
    // same panel Library ZIP as libbgmi.so and install as its siblings.
    public static final String JAVA_LIB_NAME = "libJava.so";
    public static final String SOCK64_NAME = "sock64";

    // A plain file, not SharedPreferences: the virtual game process writes the
    // failure and the main UI process reads it, and SharedPreferences caches
    // are per-process. A file has no cache and is visible immediately.
    private static final String ERROR_FILE = "loader_error.txt";

    public static final long PAGE_4K = 4096L;
    public static final long PAGE_16K = 16384L;

    private static final int PT_LOAD = 1;

    private LibManager() {
    }

    public static File loaderDir(Context context) {
        return new File(context.getFilesDir(), LOADER_DIR_NAME);
    }

    public static File stagingDir(Context context) {
        return new File(context.getFilesDir(), STAGING_DIR_NAME);
    }

    public static File libFile(Context context) {
        return libFile(context, GameTarget.BGMI);
    }

    public static File libFile(Context context, GameTarget game) {
        return new File(loaderDir(context), game.libraryName);
    }

    /** Java floating mode's game-side payload, installed beside libbgmi.so. */
    public static File javaLibFile(Context context) {
        return new File(loaderDir(context), JAVA_LIB_NAME);
    }

    /** True only when libJava.so is present, readable and a real ELF binary. */
    public static boolean isUsableJavaLib(Context context) {
        return isElf(javaLibFile(context));
    }

    public static File sock64File(Context context) {
        return new File(loaderDir(context), SOCK64_NAME);
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static String localVersion(Context context) {
        return prefs(context).getString(PREF_VERSION_KEY, "0.0");
    }

    public static String localSha(Context context) {
        return prefs(context).getString(PREF_SHA_KEY, "");
    }

    /** Version label for the UI, or null when no usable library is installed. */
    public static String installedVersion(Context context) {
        return installedVersion(context, GameTarget.BGMI);
    }

    public static String installedVersion(Context context, GameTarget game) {
        return isUsableLib(context, game) ? localVersion(context) : null;
    }

    /** Persist the installed release only after the library is verified usable. */
    @android.annotation.SuppressLint("ApplySharedPref") // called off the main thread
    public static void saveInstalled(Context context, String version, String sha256) {
        prefs(context).edit()
                .putString(PREF_VERSION_KEY, version)
                .putString(PREF_SHA_KEY, sha256 == null ? "" : sha256)
                .putString(PREF_LAST_NOTIFIED, version)
                .commit();
    }

    /** True only when the library is present, readable and a real ELF binary. */
    public static boolean isUsableLib(Context context) {
        return isUsableLib(context, GameTarget.BGMI);
    }

    public static boolean isUsableLib(Context context, GameTarget game) {
        return isElf(libFile(context, game));
    }

    public static boolean isElf(File file) {
        return GameLibraryFiles.isElf(file);
    }

    /** BGMI retains its legacy aliases; it is the only supported game. */
    public static File findLib(File root) {
        return findLib(root, GameTarget.BGMI);
    }

    public static File findLib(File root, GameTarget game) {
        return GameLibraryFiles.find(root, game);
    }

    /** Install one bundle. BGMI is required; any other payload is ignored. */
    public static boolean installRelease(Context context, File extractedRoot) {
        File bgmi = findLib(extractedRoot, GameTarget.BGMI);
        if (bgmi == null) return false;
        return installLib(context, bgmi, GameTarget.BGMI, extractedRoot);
    }

    /**
     * Install the extracted library (and the package's payload files) into
     * files/loader/ using a temp file + rename so a failed download can never
     * leave a half-written library behind.
     */
    public static boolean installLib(Context context, File found) {
        return installLib(context, found, GameTarget.BGMI);
    }

    public static boolean installLib(Context context, File found, GameTarget game) {
        return installLib(context, found, game, found != null ? found.getParentFile() : null);
    }

    private static boolean installLib(Context context, File found, GameTarget game, File payloadRoot) {
        if (found == null || !isElf(found)
                // libbgmilite.so (BGMI Air) can never stand in for libbgmi.so.
                || "libbgmilite.so".equalsIgnoreCase(found.getName())) {
            Log.e(TAG, "Release ZIP did not contain a usable ELF library");
            return false;
        }
        File dir = loaderDir(context);
        if (!dir.exists() && !dir.mkdirs()) {
            Log.e(TAG, "Cannot create " + dir.getAbsolutePath());
            return false;
        }

        // The panel package layout is free-form: sock64 (the Java floating
        // mode daemon) and payload .so files may sit in ANY folder of the
        // ZIP, so scan the whole extracted tree, not just the lib's folder.
        if (payloadRoot != null && !copyPayloads(payloadRoot, dir)) return false;

        File target = libFile(context, game);
        if (!found.getAbsolutePath().equals(target.getAbsolutePath())) {
            if (!copy(found, target)) return false;
        }
        if (!isUsableLib(context, game)) {
            Log.e(TAG, "Installed library failed ELF validation at " + target);
            return false;
        }
        setPermissions(dir);
        Log.i(TAG, "Loader library ready: " + target.getAbsolutePath()
                + " (" + target.length() + " bytes)");
        String problem = alignmentProblem(target);
        if (problem != null) Log.w(TAG, problem);
        return true;
    }

    /** Recursively copy the package's payloads (sock64, payload .so's) into the loader dir. */
    private static boolean copyPayloads(File node, File dir) {
        if (node == null || !node.exists()) return true;
        if (node.isDirectory()) {
            File[] files = node.listFiles();
            if (files != null) for (File file : files) if (!copyPayloads(file, dir)) return false;
            return true;
        }
        String name = node.getName();
        // Java floating mode's ESP daemon ships in the same ZIP.
        if (SOCK64_NAME.equalsIgnoreCase(name)) {
            File target = new File(dir, SOCK64_NAME);
            return node.getAbsolutePath().equals(target.getAbsolutePath()) || copy(node, target);
        }
        if (!name.endsWith(".so")) return true;
        // Game payloads are installed explicitly, never as each other's dependencies.
        if (GameTarget.isGameLibrary(name) || !isElf(node)) return true;
        File target = new File(dir, name);
        return node.getAbsolutePath().equals(target.getAbsolutePath()) || copy(node, target);
    }

    private static boolean copy(File source, File target) {
        File temp = new File(target.getParentFile(), target.getName() + ".tmp");
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(source);
            out = new FileOutputStream(temp, false);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            out.flush();
            try {
                ((FileOutputStream) out).getFD().sync();
            } catch (IOException ignored) {
                // Best effort durability before the rename.
            }
            closeQuietly(out);
            out = null;
            if (target.exists() && !target.delete()) {
                Log.w(TAG, "Could not remove previous " + target.getName());
            }
            if (!temp.renameTo(target)) {
                Log.e(TAG, "Could not rename " + temp + " to " + target);
                return false;
            }
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Copy failed " + source + " -> " + target + ": " + e.getMessage());
            return false;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
            if (temp.exists()) temp.delete();
        }
    }

    // ------------------------------------------------------------------
    // Android 15+ / 16 KB page-size support
    // ------------------------------------------------------------------

    /** Real kernel page size (4096 on older phones, 16384 on newer ones). */
    public static long pageSize() {
        try {
            long value = Os.sysconf(OsConstants._SC_PAGESIZE);
            return value > 0 ? value : PAGE_4K;
        } catch (Throwable t) {
            Log.w(TAG, "sysconf(_SC_PAGESIZE) unavailable: " + t);
            return PAGE_4K;
        }
    }

    /**
     * Smallest PT_LOAD p_align in an ELF file, or -1 when it cannot be read.
     * Works for both ELF32 and ELF64 little-endian binaries (all Android ABIs).
     */
    public static long minLoadAlignment(File file) {
        if (!isElf(file)) return -1L;
        RandomAccessFile raf = null;
        try {
            raf = new RandomAccessFile(file, "r");
            byte[] header = new byte[64];
            raf.readFully(header);
            boolean is64 = (header[4] & 0xFF) == 2;
            boolean little = (header[5] & 0xFF) == 1;
            if (!little) return -1L; // Android ABIs are little-endian

            long phoff;
            int phentsize;
            int phnum;
            if (is64) {
                phoff = le64(header, 32);
                phentsize = le16(header, 54);
                phnum = le16(header, 56);
            } else {
                phoff = le32(header, 28);
                phentsize = le16(header, 42);
                phnum = le16(header, 44);
            }
            if (phoff <= 0 || phentsize < (is64 ? 56 : 32) || phnum <= 0 || phnum > 4096
                    || (long) phentsize * phnum > (1L << 20)) {
                return -1L;
            }
            byte[] table = new byte[phentsize * phnum];
            raf.seek(phoff);
            raf.readFully(table);

            long min = Long.MAX_VALUE;
            for (int i = 0; i < phnum; i++) {
                int at = i * phentsize;
                if (le32(table, at) != PT_LOAD) continue;
                long align = is64 ? le64(table, at + 48) : le32(table, at + 28);
                if (align > 0 && align < min) min = align;
            }
            return min == Long.MAX_VALUE ? -1L : min;
        } catch (Exception e) {
            Log.w(TAG, "Cannot read ELF program headers from " + file + ": " + e);
            return -1L;
        } finally {
            closeQuietly(raf);
        }
    }

    /**
     * A human-readable reason why this library cannot be dlopen()'d on the
     * current device, or null when the ELF alignment is compatible.
     */
    public static String alignmentProblem(File file) {
        if (file == null || !file.isFile()) return "loader library is missing";
        long page = pageSize();
        long align = minLoadAlignment(file);
        if (align < 0) return "loader library is not a valid ELF file";
        if (page > PAGE_4K && align < page) {
            return "This device uses " + page + "-byte memory pages but " + file.getName()
                    + " is only " + align + "-byte aligned. Rebuild the library with "
                    + "-Wl,-z,max-page-size=16384 (NDK r27+), or enable "
                    + "\"Run app with page size compat mode\" in App info > Advanced.";
        }
        return null;
    }

    /**
     * Android 17 (API 37) extends Safer Dynamic Code Loading to native files:
     * anything passed to System.load() must be read-only. The old code made the
     * downloaded library writable, which is exactly the failing case.
     */
    public static boolean makeReadOnly(File file) {
        if (file == null || !file.isFile()) return false;
        try {
            Os.chmod(file.getAbsolutePath(), 0444);
        } catch (Throwable t) {
            // Older platforms without Os.chmod still honour File.setReadOnly().
            file.setReadOnly();
        }
        boolean readOnly = !file.canWrite();
        if (!readOnly) Log.w(TAG, "Could not mark " + file.getName() + " read-only");
        return readOnly;
    }

    /** Java floating mode's injector helper must stay executable. */
    public static boolean makeExecutable(File file) {
        if (file == null || !file.isFile()) return false;
        try {
            Os.chmod(file.getAbsolutePath(), 0755);
        } catch (Throwable t) {
            file.setReadable(true, false);
            file.setWritable(true, true);
            return file.setExecutable(true, false);
        }
        return true;
    }

    /** One-line dump for logcat / support tickets. */
    public static String diagnostics(Context context) {
        return diagnostics(context, GameTarget.BGMI);
    }

    public static String diagnostics(Context context, GameTarget game) {
        File lib = libFile(context, game);
        String abi = Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0
                ? Build.SUPPORTED_ABIS[0] : "unknown";
        return "sdk=" + Build.VERSION.SDK_INT
                + " abi=" + abi
                + " page=" + pageSize()
                + " lib=" + (lib.isFile() ? lib.length() + "B" : "missing")
                + " align=" + minLoadAlignment(lib)
                + " writable=" + (lib.isFile() && lib.canWrite())
                + " game=" + game.packageName
                + " lastError=" + lastLoadError(context, game);
    }

    private static File errorFile(Context context, GameTarget game) {
        return new File(context.getFilesDir(), ERROR_FILE);
    }

    public static void recordLoadSuccess(Context context, String path) {
        recordLoadSuccess(context, GameTarget.BGMI, path);
    }

    public static void recordLoadSuccess(Context context, GameTarget game, String path) {
        Log.i(TAG, "Loader load succeeded: " + path);
        clearLoadError(context, game);
    }

    public static void recordLoadError(Context context, String message) {
        recordLoadError(context, GameTarget.BGMI, message);
    }

    public static void recordLoadError(Context context, GameTarget game, String message) {
        if (message == null) message = "unknown error";
        OutputStream out = null;
        try {
            out = new FileOutputStream(errorFile(context, game), false);
            out.write(message.getBytes("UTF-8"));
            out.flush();
        } catch (Exception e) {
            Log.w(TAG, "Cannot persist load error: " + e);
        } finally {
            closeQuietly(out);
        }
    }

    public static String lastLoadError(Context context) {
        return lastLoadError(context, GameTarget.BGMI);
    }

    public static String lastLoadError(Context context, GameTarget game) {
        File file = errorFile(context, game);
        if (!file.isFile() || file.length() > 8192) return "";
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            byte[] buffer = new byte[(int) file.length()];
            int read = in.read(buffer);
            return read > 0 ? new String(buffer, 0, read, "UTF-8").trim() : "";
        } catch (Exception e) {
            return "";
        } finally {
            closeQuietly(in);
        }
    }

    public static void clearLoadError(Context context) {
        clearLoadError(context, GameTarget.BGMI);
    }

    public static void clearLoadError(Context context, GameTarget game) {
        File file = errorFile(context, game);
        if (file.exists() && !file.delete()) {
            Log.w(TAG, "Could not clear " + ERROR_FILE);
        }
    }

    private static int le16(byte[] b, int at) {
        return (b[at] & 0xFF) | ((b[at + 1] & 0xFF) << 8);
    }

    private static long le32(byte[] b, int at) {
        return (b[at] & 0xFFL) | ((b[at + 1] & 0xFFL) << 8)
                | ((b[at + 2] & 0xFFL) << 16) | ((b[at + 3] & 0xFFL) << 24);
    }

    private static long le64(byte[] b, int at) {
        return le32(b, at) | (le32(b, at + 4) << 32);
    }

    // ------------------------------------------------------------------

    public static void setPermissions(File node) {
        if (node == null || !node.exists()) return;
        if (node.isDirectory()) {
            try {
                Os.chmod(node.getAbsolutePath(), 0755);
            } catch (Throwable ignored) {
            }
            File[] files = node.listFiles();
            if (files != null) for (File file : files) setPermissions(file);
        } else if (node.getName().endsWith(".so")) {
            // Native code must be read-only before System.load() on API 37.
            makeReadOnly(node);
        } else if (SOCK64_NAME.equalsIgnoreCase(node.getName())) {
            // The injector helper is executed, not dlopen()'d: keep it +x.
            makeExecutable(node);
        } else {
            node.setReadable(true, false);
            node.setWritable(true, false);
            node.setExecutable(false, false);
        }
    }

    public static void deleteRecursive(File node) {
        if (node == null || !node.exists()) return;
        if (node.isDirectory()) {
            File[] files = node.listFiles();
            if (files != null) for (File file : files) deleteRecursive(file);
        }
        node.delete();
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (IOException ignored) {
        }
    }
}
