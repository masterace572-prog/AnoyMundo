package com.xlox.utils;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Locale;
import java.util.zip.Adler32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Best-effort bytecode patch for the bundled Via browser (5.6.1 + 7.7.0 sites).
 *
 * <p>After a web login (Twitter/Discord authorize) Via redirects to the
 * game's callback URL. For a cross-domain redirect Via stops and asks
 * {@code Open in app?} first; only the user's tap on the confirmation
 * actually opens the game. That makes the documented first-login flow
 * need a second manual tap inside a cloned guest app the user may not
 * even realize is running.
 *
 * <p>No Via preference changes this: the gate
 * ({@code Lh/a/v/s8$j;->I(...)} returning 3 after showing the dialog)
 * is only confirmed by the dialog callback. This patch therefore
 * rewrites the one spot where the dialog would be shown so it calls
 * the same confirm callback immediately ({@code J(tabId, url)}, which
 * opens the URL externally) and returns the same "handled" code the
 * dialog path returned. Every other Via behavior is untouched.
 *
 * <p>The patch is deliberately brittle-tolerant: the dex layout is
 * located by class/method names and every expected opcode around the
 * patch site is verified before a single byte is written. Any
 * mismatch (different Via build, corrupt dex, engine-unfriendly
 * output) makes {@link #tryPatch(File)} return null and the caller
 * installs the untouched bundled APK. When the engine rejects the
 * rebuilt APK, {@link #disable(File)} records a marker so later
 * installs skip the patch instead of failing slowly every time.
 *
 * <p>The rebuilt APK has its signatures stripped (the patched dex no
 * longer matches the original signing block); the clone engine
 * parses APKs itself when installing into the virtual space.
 */
final class ViaPatch {

    private static final String TAG = "ViaPatch";
    private static final String PATCHED_NAME = "via-ao.apk";
    private static final String DISABLED_NAME = "via-ao.disabled";
    private static final String INSTALLED_NAME = "via-ao.installed";
    private static final String PATCHED_MARKER = "via-ao.patched";
    private static final String ATTEMPTED_MARKER = "via-ao.attempted";
    private static final String FORCE_MARKER = "via-ao.force";
    private static final long FORCE_GEN = 1L;
    private static final String DEX_ENTRY = "classes.dex";

    // The navigation handler that shows the confirmation dialog.
    private static final String TARGET_CLASS = "Lh/a/v/s8$j;";
    private static final String TARGET_METHOD = "I";
    private static final String TARGET_DESC =
            "(Ld/h/a/f/a;Landroid/webkit/WebResourceRequest;Ljava/lang/String;)I";
    // Its confirm callback: opens the URL in the target app.
    private static final String CONFIRM_METHOD = "J";
    private static final String CONFIRM_DESC = "(ILjava/lang/String;)V";

    // Patch site (byte offsets inside that method's insns): the dialog
    // block starts right after the tab-id computation; see patchDex.
    private static final int PATCH_AT = 172;
    private static final int PATCH_END = 280;

    // Second site (Via 7.7.0): Lmark/via/browser/d$q;->n(...) shows
    // the same confirmation from its prompt block. At insns+276 it
    // invoke-directs the Lrp; listener <init> and at insns+282 shows
    // the prompt via ab2.t(...); replacing those two invokes with
    // const/4 v3,#0 + invoke-static J(this, tabId, url, null)
    // auto-confirms exactly like the 5.6.1 site above (J is the
    // static confirm the listener's onClick calls). Byte offsets
    // and every anchor (opcodes + both method refs) verified
    // against the bundled 7.7.0 dex before writing.
    private static final String TARGET2_CLASS = "Lmark/via/browser/d$q;";
    private static final String TARGET2_METHOD = "n";
    private static final String TARGET2_DESC = "(Lf5;Lqj3;)Z";
    private static final String CONFIRM2_METHOD = "J";
    private static final String CONFIRM2_DESC =
            "(Lmark/via/browser/d$q;ILjava/lang/String;Landroid/view/View;)V";
    private static final String LISTENER_CLASS = "Lrp;";
    private static final String LISTENER_INIT_DESC =
            "(Lmark/via/browser/d$q;ILjava/lang/String;)V";
    private static final String PROMPT_CLASS = "Lab2;";
    private static final String PROMPT_METHOD = "t";
    private static final String PROMPT_DESC =
            "(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V";
    private static final int PATCH2_AT = 276;

    private ViaPatch() {
    }

    /**
     * Returns a patched copy of the bundled Via APK (signatures
     * stripped, confirmation auto-confirmed), or null when patching is
     * unavailable/disabled. Never throws. Blocking: background only.
     */
    static File tryPatch(File originalApk) {
        try {
            if (originalApk == null || !originalApk.isFile()) return null;
            File dir = originalApk.getParentFile();
            if (dir == null || isDisabled(dir)) return null;
            byte[] dex = readEntry(originalApk, DEX_ENTRY);
            if (dex == null) return null;
            byte[] patchedDex = patchDex(dex);
            if (patchedDex == null) {
                Log.i(TAG, "Bundled Via dex does not match the auto-open patch layout; "
                        + "installing it unchanged");
                return null;
            }
            File out = new File(dir, PATCHED_NAME);
            File temp = new File(dir, PATCHED_NAME + ".tmp");
            deleteQuietly(temp);
            try (ZipFile zin = new ZipFile(originalApk);
                 FileOutputStream fos = new FileOutputStream(temp);
                 ZipOutputStream zos = new ZipOutputStream(fos)) {
                Enumeration<? extends ZipEntry> entries = zin.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (isSignatureEntry(name)) continue;
                    ZipEntry copy = new ZipEntry(name);
                    copy.setTime(entry.getTime());
                    zos.putNextEntry(copy);
                    if (DEX_ENTRY.equals(name)) {
                        zos.write(patchedDex);
                    } else {
                        try (InputStream in = zin.getInputStream(entry)) {
                            if (in != null) copyStream(in, zos);
                        }
                    }
                    zos.closeEntry();
                }
                zos.flush();
                try {
                    fos.getFD().sync();
                } catch (IOException ignored) {
                    // Best effort durability.
                }
            } catch (Throwable t) {
                deleteQuietly(temp);
                Log.w(TAG, "Could not build the auto-open Via APK", t);
                return null;
            }
            deleteQuietly(out);
            if (!temp.renameTo(out)) {
                deleteQuietly(temp);
                return null;
            }
            out.setReadable(true, false);
            Log.i(TAG, "Bundled Via auto-open build ready (login redirects open the app directly)");
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "Via auto-open patch unavailable", t);
            return null;
        }
    }

    /** Records that the engine rejected the patched build; never patched again. */
    static void disable(File dir) {
        writeMarker(dir, DISABLED_NAME);
    }

    /**
     * True when the currently cloned Via predates the auto-open
     * build (neither settled nor disabled marker on disk yet), so
     * the caller replaces the clone once instead of early-returning
     * on it forever.
     */
    static boolean needsRefresh(File dir) {
        try {
            return dir != null
                    && !new File(dir, INSTALLED_NAME).isFile()
                    && !isDisabled(dir);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Records that the current clone is settled (auto-open build,
     * host clone, or original fallback) and must not be force
     * refreshed again.
     */
    static void markInstalled(File dir) {
        writeMarker(dir, INSTALLED_NAME);
    }

    /**
     * True when the cloned Via predates the auto-open build for the
     * currently bundled asset: the patched-build marker does not
     * match this asset's fingerprint and no install attempt has
     * been recorded for it yet. One refresh per asset version —
     * if the patch cannot apply (layout mismatch or engine
     * rejection), the attempt marker stops further refreshes until
     * the bundled asset changes. Fail-open (false) when
     * unverifiable, so logins keep working with the prompt.
     */
    static boolean needsPatchRefresh(File dir, long stamp) {
        try {
            if (dir == null || stamp == 0L || isDisabled(dir)) return false;
            if (readStamp(dir, PATCHED_MARKER) == stamp) return false;
            if (readStamp(dir, ATTEMPTED_MARKER) != stamp) return true;
            // One-time rescue: clones installed by builds that
            // marked a host/original install as "attempted" before
            // this state existed never retry the bundled patch.
            // Refresh once to the bundled build; the attempt/force
            // markers written by that install stop any loop.
            return readStamp(dir, FORCE_MARKER) < FORCE_GEN;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Compact patch state for the in-app support report (booleans only). */
    public static String patchState(File dir, long stamp) {
        try {
            boolean patched = stamp != 0L && readStamp(dir, PATCHED_MARKER) == stamp;
            boolean attempted = stamp != 0L && readStamp(dir, ATTEMPTED_MARKER) == stamp;
            boolean forced = readStamp(dir, FORCE_MARKER) >= FORCE_GEN;
            return "patched=" + patched + " attempted=" + attempted
                    + " forced=" + forced + " disabled=" + isDisabled(dir);
        } catch (Throwable t) {
            return "patched=? attempted=? forced=? disabled=?";
        }
    }

    /** Records that the current clone came from the auto-open patched build. */
    static void markPatched(File dir, long stamp) {
        writeMarkerText(dir, PATCHED_MARKER, stamp);
        writeMarkerText(dir, FORCE_MARKER, FORCE_GEN);
    }

    /** Records that a patch install was attempted for this asset fingerprint. */
    static void markAttempted(File dir, long stamp) {
        writeMarkerText(dir, ATTEMPTED_MARKER, stamp);
        writeMarkerText(dir, FORCE_MARKER, FORCE_GEN);
    }

    private static long readStamp(File dir, String name) {
        try {
            File f = new File(dir, name);
            if (!f.isFile()) return 0L;
            byte[] buf = new byte[32];
            int n;
            try (InputStream in = new FileInputStream(f)) {
                n = in.read(buf);
            }
            if (n <= 0) return 0L;
            return Long.parseLong(new String(buf, 0, n, StandardCharsets.UTF_8).trim());
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static void writeMarkerText(File dir, String name, long stamp) {
        if (dir == null || stamp == 0L) return;
        try {
            if (!dir.exists()) dir.mkdirs();
            File tmp = new File(dir, name + ".tmp");
            try (OutputStream os = new FileOutputStream(tmp)) {
                os.write(Long.toString(stamp).getBytes(StandardCharsets.UTF_8));
            }
            File target = new File(dir, name);
            if (!tmp.renameTo(target)) {
                if (target.exists()) target.delete();
                if (!tmp.renameTo(target)) tmp.delete();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not record Via patch marker " + name, t);
        }
    }

    private static void writeMarker(File dir, String name) {
        try {
            if (dir == null) return;
            if (!dir.exists()) dir.mkdirs();
            try (OutputStream os = new FileOutputStream(new File(dir, name))) {
                os.write(1);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not record Via patch marker " + name, t);
        }
    }

    private static boolean isDisabled(File dir) {
        return new File(dir, DISABLED_NAME).isFile();
    }

    /**
     * Rewrites the dialog-showing block of the target method into an
     * immediate confirm call plus the same handled return code, then
     * fixes the dex header checksum/signature. Returns null (dex
     * untouched) when anything about the expected layout differs.
     */
    private static byte[] patchDex(byte[] dex) throws Exception {
        byte[] patched = patchDex561(dex);
        return patched != null ? patched : patchDex77(dex);
    }

    private static byte[] patchDex561(byte[] dex) throws Exception {
        if (dex.length < 112) return null;
        if (dex[0] != 'd' || dex[1] != 'e' || dex[2] != 'x' || dex[3] != '\n') return null;
        int stringIdsSize = u32(dex, 0x38);
        int stringIdsOff = u32(dex, 0x3C);
        int typeIdsSize = u32(dex, 0x40);
        int typeIdsOff = u32(dex, 0x44);
        int protoIdsOff = u32(dex, 0x4C);
        int methodIdsSize = u32(dex, 0x58);
        int methodIdsOff = u32(dex, 0x5C);
        int classDefsSize = u32(dex, 0x60);
        int classDefsOff = u32(dex, 0x64);
        if (stringIdsSize <= 0 || typeIdsSize <= 0 || methodIdsSize <= 0
                || classDefsSize <= 0) {
            return null;
        }
        int classType = -1;
        int classDataOff = 0;
        for (int i = 0; i < classDefsSize; i++) {
            int def = classDefsOff + i * 32;
            int type = u32(dex, def);
            if (type < typeIdsSize
                    && TARGET_CLASS.equals(typeName(dex, stringIdsOff, typeIdsOff, type))) {
                classType = type;
                classDataOff = u32(dex, def + 24);
                break;
            }
        }
        if (classType < 0 || classDataOff <= 0) return null;
        int confirmId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, classType, CONFIRM_METHOD, CONFIRM_DESC);
        int targetId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, classType, TARGET_METHOD, TARGET_DESC);
        if (confirmId < 0 || targetId < 0) return null;
        int codeOff = findCodeOff(dex, classDataOff, targetId);
        if (codeOff <= 0) return null;
        int registers = u16(dex, codeOff);
        int tries = u16(dex, codeOff + 6);
        int insnsSize = u32(dex, codeOff + 12);
        if (registers < 9 || tries != 0 || insnsSize * 2 < PATCH_END) return null;
        int insns = codeOff + 16;
        // const/4 v1, #3 near the method head.
        if ((dex[insns + 12] & 0xff) != 0x12 || (dex[insns + 13] & 0xff) != 0x31) return null;
        // goto +2 into the block right after the tab-id computation.
        if ((dex[insns + 168] & 0xff) != 0x28 || (dex[insns + 169] & 0xff) != 0x02) return null;
        // invoke-virtual (String.isEmpty) at the block head.
        if ((dex[insns + PATCH_AT] & 0xff) != 0x6e) return null;
        // return v1 just before the super.I fallback we must preserve.
        if (u16(dex, insns + 278) != 0x010f) return null;
        if ((dex[insns + PATCH_END] & 0xff) != 0x6f) return null;
        // invoke-direct {v5=this, v6=tabId, v8=url}, confirm J(I String)
        put16(dex, insns + PATCH_AT, 0x3070);
        put16(dex, insns + PATCH_AT + 2, confirmId);
        put16(dex, insns + PATCH_AT + 4, 0x0865);
        // const/4 v1, #3 ; return v1  (the dialog path's handled code)
        put16(dex, insns + PATCH_AT + 6, 0x3112);
        put16(dex, insns + PATCH_AT + 8, 0x010f);
        for (int p = insns + PATCH_AT + 10; p < insns + PATCH_END; p += 2) {
            put16(dex, p, 0);
        }
        return finishDex(dex);
    }


    /**
     * Via 7.7.0 site: in Lmark/via/browser/d$q;->n the prompt block
     * builds the confirm listener (insns+272 new-instance, +276
     * invoke-direct <init>) and shows it (+282 invoke-static
     * ab2.t). Replacing the two invokes with const/4 v3,#0 +
     * invoke-static J(this, tabId, url, null) opens the target app
     * immediately and falls through to the same return-1 handled
     * code. No branch in this method targets the replaced insns.
     */
    private static byte[] patchDex77(byte[] dex) throws Exception {
        int stringIdsSize = u32(dex, 0x38);
        int stringIdsOff = u32(dex, 0x3C);
        int typeIdsSize = u32(dex, 0x40);
        int typeIdsOff = u32(dex, 0x44);
        int protoIdsOff = u32(dex, 0x4C);
        int methodIdsSize = u32(dex, 0x58);
        int methodIdsOff = u32(dex, 0x5C);
        int classDefsSize = u32(dex, 0x60);
        int classDefsOff = u32(dex, 0x64);
        if (stringIdsSize <= 0 || typeIdsSize <= 0 || methodIdsSize <= 0
                || classDefsSize <= 0) {
            return null;
        }
        int classType = -1;
        int classDataOff = 0;
        for (int i = 0; i < classDefsSize; i++) {
            int def = classDefsOff + i * 32;
            int type = u32(dex, def);
            if (type < typeIdsSize
                    && TARGET2_CLASS.equals(typeName(dex, stringIdsOff, typeIdsOff, type))) {
                classType = type;
                classDataOff = u32(dex, def + 24);
                break;
            }
        }
        if (classType < 0 || classDataOff <= 0) return null;
        int listenerType = findType(dex, stringIdsOff, typeIdsOff, typeIdsSize, LISTENER_CLASS);
        int promptType = findType(dex, stringIdsOff, typeIdsOff, typeIdsSize, PROMPT_CLASS);
        if (listenerType < 0 || promptType < 0) return null;
        int confirmId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, classType, CONFIRM2_METHOD, CONFIRM2_DESC);
        int targetId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, classType, TARGET2_METHOD, TARGET2_DESC);
        int initId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, listenerType, "<init>", LISTENER_INIT_DESC);
        int promptId = findMethod(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                methodIdsOff, methodIdsSize, promptType, PROMPT_METHOD, PROMPT_DESC);
        if (confirmId < 0 || targetId < 0 || initId < 0 || promptId < 0) return null;
        int codeOff = findCodeOff(dex, classDataOff, targetId);
        if (codeOff <= 0) return null;
        int registers = u16(dex, codeOff);
        int insnsSize = u32(dex, codeOff + 12);
        if (registers < 9 || insnsSize * 2 < PATCH2_AT + 14) return null;
        int insns = codeOff + 16;
        // new-instance v5, Lrp; right before the replaced invokes.
        if (u16(dex, insns + 272) != 0x0522) return null;
        // invoke-direct {v5,v6,v7,v8} Lrp.<init> (word count in bits 12-15).
        if (u16(dex, insns + PATCH2_AT) != 0x4070) return null;
        if (u16(dex, insns + PATCH2_AT + 2) != initId) return null;
        // invoke-static {v2,v0,v3,v4,v5} ab2.t (5 words, G=v5).
        if (u16(dex, insns + PATCH2_AT + 6) != 0x5571) return null;
        if (u16(dex, insns + PATCH2_AT + 8) != promptId) return null;
        // return v1 (handled) right after the prompt block.
        if (u16(dex, insns + PATCH2_AT + 12) != 0x010f) return null;
        // const/4 v3, #0 (null View for the confirm call)
        put16(dex, insns + PATCH2_AT, 0x0312);
        // invoke-static {v6,this; v7,tabId; v8,url; v3,null} J(...)
        put16(dex, insns + PATCH2_AT + 2, 0x4071);
        put16(dex, insns + PATCH2_AT + 4, confirmId);
        put16(dex, insns + PATCH2_AT + 6, 0x3876);
        put16(dex, insns + PATCH2_AT + 8, 0);
        put16(dex, insns + PATCH2_AT + 10, 0);
        return finishDex(dex);
    }

    private static byte[] finishDex(byte[] dex) throws Exception {
        byte[] signature = MessageDigest.getInstance("SHA-1")
                .digest(Arrays.copyOfRange(dex, 32, dex.length));
        System.arraycopy(signature, 0, dex, 12, signature.length);
        Adler32 adler = new Adler32();
        adler.update(dex, 12, dex.length - 12);
        put32(dex, 8, (int) adler.getValue());
        return dex;
    }

    private static int findType(byte[] dex, int stringIdsOff, int typeIdsOff,
                                int typeIdsSize, String name) {
        for (int i = 0; i < typeIdsSize; i++) {
            if (name.equals(typeName(dex, stringIdsOff, typeIdsOff, i))) return i;
        }
        return -1;
    }

    private static int findMethod(byte[] dex, int stringIdsOff, int typeIdsOff,
                                  int protoIdsOff, int methodIdsOff, int methodIdsSize,
                                  int classType, String name, String desc) {
        for (int i = 0; i < methodIdsSize; i++) {
            int base = methodIdsOff + i * 8;
            if (u16(dex, base) != classType) continue;
            if (!name.equals(stringAt(dex, stringIdsOff, u32(dex, base + 4)))) continue;
            if (desc.equals(descriptorOf(dex, stringIdsOff, typeIdsOff, protoIdsOff,
                    u16(dex, base + 2)))) {
                return i;
            }
        }
        return -1;
    }

    /** Walks class_data (uleb128 counts/deltas) to the method's code_off. */
    private static int findCodeOff(byte[] dex, int classDataOff, int methodId) {
        int[] p = {classDataOff};
        int staticFields = uleb(dex, p);
        int instanceFields = uleb(dex, p);
        int directMethods = uleb(dex, p);
        int virtualMethods = uleb(dex, p);
        for (int i = 0; i < staticFields + instanceFields; i++) {
            uleb(dex, p);
            uleb(dex, p);
        }
        for (int section = 0; section < 2; section++) {
            int count = section == 0 ? directMethods : virtualMethods;
            int idx = 0;
            for (int i = 0; i < count; i++) {
                idx += uleb(dex, p);
                uleb(dex, p); // access flags
                int codeOff = uleb(dex, p);
                if (idx == methodId) return codeOff;
            }
        }
        return 0;
    }

    private static String descriptorOf(byte[] dex, int stringIdsOff, int typeIdsOff,
                                       int protoIdsOff, int protoIdx) {
        int base = protoIdsOff + protoIdx * 12;
        StringBuilder sb = new StringBuilder("(");
        int paramsOff = u32(dex, base + 8);
        if (paramsOff != 0) {
            int count = u32(dex, paramsOff);
            for (int i = 0; i < count; i++) {
                sb.append(typeName(dex, stringIdsOff, typeIdsOff,
                        u16(dex, paramsOff + 4 + i * 2)));
            }
        }
        sb.append(')');
        sb.append(typeName(dex, stringIdsOff, typeIdsOff, u32(dex, base + 4)));
        return sb.toString();
    }

    private static String typeName(byte[] dex, int stringIdsOff, int typeIdsOff, int typeIdx) {
        return stringAt(dex, stringIdsOff, u32(dex, typeIdsOff + typeIdx * 4));
    }

    private static String stringAt(byte[] dex, int stringIdsOff, int stringIdx) {
        int[] p = {u32(dex, stringIdsOff + stringIdx * 4)};
        uleb(dex, p); // utf16 length, not needed
        int start = p[0];
        int end = start;
        while (end < dex.length && dex[end] != 0) end++;
        return new String(dex, start, end - start, StandardCharsets.UTF_8);
    }

    private static int uleb(byte[] dex, int[] p) {
        int result = 0;
        int shift = 0;
        for (int i = 0; i < 5; i++) {
            int b = dex[p[0]++] & 0xff;
            result |= (b & 0x7f) << shift;
            if ((b & 0x80) == 0) return result;
            shift += 7;
        }
        throw new IllegalArgumentException("uleb128 too long");
    }

    private static int u16(byte[] dex, int off) {
        return (dex[off] & 0xff) | ((dex[off + 1] & 0xff) << 8);
    }

    private static int u32(byte[] dex, int off) {
        return (dex[off] & 0xff) | ((dex[off + 1] & 0xff) << 8)
                | ((dex[off + 2] & 0xff) << 16) | ((dex[off + 3] & 0xff) << 24);
    }

    private static void put16(byte[] dex, int off, int value) {
        dex[off] = (byte) value;
        dex[off + 1] = (byte) (value >>> 8);
    }

    private static void put32(byte[] dex, int off, int value) {
        dex[off] = (byte) value;
        dex[off + 1] = (byte) (value >>> 8);
        dex[off + 2] = (byte) (value >>> 16);
        dex[off + 3] = (byte) (value >>> 24);
    }

    private static byte[] readEntry(File apk, String name) throws IOException {
        try (ZipFile zip = new ZipFile(apk)) {
            ZipEntry entry = zip.getEntry(name);
            if (entry == null) return null;
            try (InputStream in = zip.getInputStream(entry);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                if (in == null) return null;
                copyStream(in, out);
                return out.toByteArray();
            }
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[131072];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    /** True for v1 signature files; the v2 block is dropped by the rebuild. */
    private static boolean isSignatureEntry(String name) {
        if (name == null) return false;
        String upper = name.toUpperCase(Locale.ROOT);
        if (!upper.startsWith("META-INF/")) return false;
        return upper.endsWith(".SF") || upper.endsWith(".RSA") || upper.endsWith(".DSA")
                || upper.endsWith(".EC") || upper.contains("/SIG-");
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Log.w(TAG, "Could not delete " + file.getName());
        }
    }
}
