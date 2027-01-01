package com.xlox.utils;

import android.app.Application;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Filesystem behavior of the production same-directory replacement helper. */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 28)
public class FileReplaceTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void completedStagedFileReplacesTarget() throws Exception {
        File target = temporary.newFile("target");
        File staged = temporary.newFile("staged");
        write(target, "old");
        write(staged, "new");

        assertTrue(FileReplace.replace(staged, target));
        assertFalse(staged.exists());
        assertEquals("new", read(target));
    }

    @Test
    public void refusedRenamePreservesKnownGoodTarget() throws Exception {
        File target = temporary.newFile("target");
        File staged = new File(temporary.getRoot(), "staged") {
            @Override public boolean renameTo(File destination) { return false; }
        };
        write(target, "known-good");
        write(staged, "broken");

        assertFalse(FileReplace.replace(staged, target));
        assertEquals("known-good", read(target));
    }

    private static void write(File file, String value) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file, false)) {
            out.write(value.getBytes("UTF-8"));
        }
    }

    private static String read(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            int offset = 0;
            while (offset < bytes.length) {
                int count = in.read(bytes, offset, bytes.length - offset);
                if (count < 0) break;
                offset += count;
            }
            return new String(bytes, 0, offset, "UTF-8");
        }
    }
}
