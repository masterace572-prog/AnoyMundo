package com.xlox.utils;

import java.io.File;
import java.io.IOException;

/** Same-directory replacement of a completed temporary file. */
public final class FileReplace {
    private FileReplace() { }

    /**
     * Renames {@code staged} over {@code target} without deleting the target
     * first. Both files must be in the same canonical directory so the rename
     * stays on one filesystem. The previous target is left alone when the
     * platform refuses the rename.
     */
    public static boolean replace(File staged, File target) {
        if (staged == null || target == null) return false;
        try {
            File stagedCanonical = staged.getCanonicalFile();
            File targetCanonical = target.getCanonicalFile();
            File parent = targetCanonical.getParentFile();
            if (parent == null || !parent.equals(stagedCanonical.getParentFile())
                    || stagedCanonical.equals(targetCanonical)) return false;
            // Do not delete target here. On Android/Linux, rename(2) replaces
            // an existing regular file atomically; if it fails, target remains
            // available for the next retry.
            return staged.renameTo(target);
        } catch (IOException | SecurityException e) {
            return false;
        }
    }
}
