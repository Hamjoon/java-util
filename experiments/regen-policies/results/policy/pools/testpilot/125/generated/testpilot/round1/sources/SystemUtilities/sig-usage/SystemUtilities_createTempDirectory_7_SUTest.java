package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_7_SUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        final String prefix = "testPrefix-";
        File tempDir = null;
        try {
            // Act
            tempDir = SystemUtilities.createTempDirectory(prefix);

            // Assert basic contract
            assertNotNull("Returned File should not be null", tempDir);
            assertTrue("Returned File should exist", tempDir.exists());
            assertTrue("Returned File should be a directory", tempDir.isDirectory());
            assertTrue("Directory name should start with the supplied prefix",
                    tempDir.getName().startsWith(prefix));

            // Verify that the directory is writable (a common expectation for temp dirs)
            Path testFile = Files.createTempFile(tempDir.toPath(), "sample", ".tmp");
            assertTrue("Should be able to create a file inside the temp directory", Files.exists(testFile));
            Files.deleteIfExists(testFile);
        } finally {
            // Cleanup: attempt to delete the temporary directory recursively.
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
        // Suppress any failure – the test framework will report the original failure if any.
        file.delete();
    }
}
