package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
public class SystemUtilities_createTempDirectory_8_SBTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Use a distinctive prefix to make verification easy
        final String prefix = "sbtest_";

        // Create the temporary directory
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // Verify that the returned File is not null
        assertNotNull("Returned File should not be null", tempDir);

        // Verify that the directory actually exists on the file system
        assertTrue("Temp directory should exist", tempDir.exists());

        // Verify that it is a directory, not a regular file
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());

        // Verify that the directory name starts with the supplied prefix
        assertThat("Directory name should start with the given prefix",
                tempDir.getName(), Matchers.startsWith(prefix));

        // Verify that a second call with the same prefix yields a different directory
        File secondTempDir = SystemUtilities.createTempDirectory(prefix);
        assertNotEquals("Two calls with the same prefix should produce distinct directories",
                tempDir.getAbsolutePath(), secondTempDir.getAbsolutePath());

        // Clean up: delete the created directories (deleteOnExit is also set, but we clean now)
        // Deleting a non‑empty directory requires recursive deletion.
        deleteRecursively(tempDir);
        deleteRecursively(secondTempDir);
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
     */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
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
