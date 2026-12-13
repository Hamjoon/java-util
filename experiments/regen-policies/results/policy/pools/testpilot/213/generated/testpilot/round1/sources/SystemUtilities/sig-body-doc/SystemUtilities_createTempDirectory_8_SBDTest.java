package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class SystemUtilities_createTempDirectory_8_SBDTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        String prefix = "testPrefix_";
        File tempDir = SystemUtilities.createTempDirectory(prefix);
        try {
            // basic sanity checks
            assertNotNull("Returned directory should not be null", tempDir);
            assertTrue("Directory should exist", tempDir.exists());
            assertTrue("Returned File should be a directory", tempDir.isDirectory());
            assertTrue("Directory name should start with the supplied prefix",
                    tempDir.getName().startsWith(prefix));

            // verify we can write into the directory
            File innerFile = new File(tempDir, "inner.txt");
            assertTrue("Should be able to create a file inside the temp directory", innerFile.createNewFile());
            assertTrue("Inner file should exist after creation", innerFile.exists());
        } finally {
            // clean up the temporary directory and any files it contains
            deleteRecursively(tempDir);
        }
    }

    /**
     * Recursively delete a file or directory.
     */
    private static void deleteRecursively(File f) {
        if (f != null && f.exists()) {
            if (f.isDirectory()) {
                File[] children = f.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteRecursively(child);
                    }
                }
            }
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }
}
