package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_8_STest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        final String prefix = "myTempDir_";
        File tempDir = null;
        try {
            // Exercise the method under test
            tempDir = SystemUtilities.createTempDirectory(prefix);

            // Verify the returned File object
            assertNotNull("Returned File should not be null", tempDir);
            assertTrue("Temp directory should exist", tempDir.exists());
            assertTrue("Temp directory should be a directory", tempDir.isDirectory());
            assertThat("Directory name should start with the supplied prefix",
                    tempDir.getName(), Matchers.startsWith(prefix));

            // Verify we can write into the directory
            File testFile = new File(tempDir, "test.txt");
            assertTrue("Should be able to create a file inside the temp directory",
                    testFile.createNewFile());
            assertTrue("Created test file should exist", testFile.exists());
        } finally {
            // Clean up the temporary directory and any files it contains
            if (tempDir != null && tempDir.exists()) {
                deleteRecursively(tempDir);
            }
        }
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
