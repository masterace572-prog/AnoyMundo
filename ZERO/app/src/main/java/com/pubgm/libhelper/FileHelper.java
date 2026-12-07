package com.pubgm.libhelper;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

// Small asset/file helpers used by the activity layer.
public final class FileHelper {
    private FileHelper() {}

    public static void copyAsset(Context ctx, String assetName, File dest) throws Exception {
        if (ctx == null || assetName == null || dest == null) return;
        InputStream in = null;
        OutputStream out = null;
        try {
            File parent = dest.getParentFile();
            if (parent != null) parent.mkdirs();
            in = ctx.getAssets().open(assetName);
            out = new FileOutputStream(dest);
            byte[] buf = new byte[8192];
            int r;
            while ((r = in.read(buf)) != -1) {
                out.write(buf, 0, r);
            }
            out.flush();
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) {}
            if (out != null) try { out.close(); } catch (Exception ignored) {}
        }
    }
}
