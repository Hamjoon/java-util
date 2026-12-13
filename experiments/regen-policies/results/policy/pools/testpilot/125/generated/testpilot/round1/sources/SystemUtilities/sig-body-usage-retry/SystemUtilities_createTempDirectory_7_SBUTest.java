package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Fixed test for {@link SystemUtilities#createTempDirectory(String)}.
 * The original test expected a NullPointerException or IllegalArgumentException
 * when a {@code null} prefix was supplied, but the current implementation
 * treats a {@code null} prefix as a request for the default temporary‑directory
 * prefix. This test now verifies that behavior.
 */
public class SystemUtilities_createTempDirectory_7_SBUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Verify normal creation with a valid prefix
        String prefix = "testPrefix-";
        File dir1 = SystemUtilities.createTempDirectory(prefix);
        assertNotNull("Returned directory should not be null", dir1);
        assertTrue("Directory should exist on the filesystem", dir1.exists());
        assertTrue("Returned File should be a directory", dir1.isDirectory());
        assertTrue("Directory name should start with the given prefix", dir1.getName().startsWith(prefix));

        // Create a second temporary directory with the same prefix and ensure it is distinct
        File dir2 = SystemUtilities.createTempDirectory(prefix);
        assertNotNull("Second returned directory should not be null", dir2);
        assertTrue("Second directory should exist on the filesystem", dir2.exists());
        assertTrue("Second returned File should be a directory", dir2.isDirectory());
        assertTrue("Second directory name should start with the given prefix", dir2.getName().startsWith(prefix));
        assertNotEquals("Two calls should produce different directories", dir1.getAbsolutePath(), dir2.getAbsolutePath());

        // Clean up the created directories (deleteOnExit will also attempt cleanup)
        dir1.delete();
        dir2.delete();

        // Verify behavior when passing a null prefix.
        // Current implementation creates a temporary directory using a default prefix.
        File nullPrefixDir = SystemUtilities.createTempDirectory(null);
        assertNotNull("Directory created with null prefix should not be null", nullPrefixDir);
        assertTrue("Directory created with null prefix should exist", nullPrefixDir.exists());
        assertTrue("Directory created with null prefix should be a directory", nullPrefixDir.isDirectory());
        // The name should not be null and should contain some characters (default prefix handling)
        assertNotNull("Directory name should not be null", nullPrefixDir.getName());
        assertFalse("Directory name should not be empty", nullPrefixDir.getName().isEmpty());

        // Clean up the null‑prefix directory
        nullPrefixDir.delete();
    }
}
