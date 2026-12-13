package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_8_SBDUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Verify that a temporary directory is created with the given prefix
        String prefix = "junitPrefix-";
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // Basic assertions about the returned File
        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Directory name should start with the supplied prefix",
                tempDir.getName().startsWith(prefix));

        // Verify that we can create a file inside the directory (proves it is writable)
        File child = new File(tempDir, "child.txt");
        assertTrue("Should be able to create a file inside the temp directory", child.createNewFile());
        assertTrue("Child file should exist", child.exists());

        // Clean up the child file and the directory (deleteOnExit will also attempt this)
        assertTrue("Child file should be deletable", child.delete());
        assertTrue("Temp directory should be deletable", tempDir.delete());

        // Verify behavior when a null prefix is supplied.
        // SystemUtilities.createTempDirectory(null) should still create a directory
        // using a default prefix rather than throwing an exception.
        File nullPrefixDir = SystemUtilities.createTempDirectory(null);
        assertNotNull("Returned File should not be null when prefix is null", nullPrefixDir);
        assertTrue("Temp directory should exist when prefix is null", nullPrefixDir.exists());
        assertTrue("Temp directory should be a directory when prefix is null", nullPrefixDir.isDirectory());

        // The directory name should not be the literal string "null" and should contain
        // some default prefix (implementation‑specific). We only assert that it is non‑empty.
        assertFalse("Directory name should not be empty", nullPrefixDir.getName().isEmpty());

        // Clean up the directory created with a null prefix
        assertTrue("Temp directory created with null prefix should be deletable", nullPrefixDir.delete());
    }
}
