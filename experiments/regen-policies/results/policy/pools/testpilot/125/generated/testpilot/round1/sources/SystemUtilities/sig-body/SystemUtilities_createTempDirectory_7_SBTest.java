package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class SystemUtilities_createTempDirectory_7_SBTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        String prefix = "testPrefix_";

        // invoke the method under test
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // basic sanity checks
        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Temp directory name should start with the given prefix",
                tempDir.getName().startsWith(prefix));

        // clean up – delete the temporary directory recursively
        deleteRecursively(tempDir);
        assertFalse("Temp directory should be deleted after cleanup", tempDir.exists());
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
     * @throws IOException if an I/O error occurs
     */
    private static void deleteRecursively(File file) throws IOException {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        // Use Files.deleteIfExists to avoid throwing if the file was already removed
        Path path = file.toPath();
        Files.deleteIfExists(path);
    }
}
