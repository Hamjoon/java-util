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

        // Verify that passing a null prefix results in a NullPointerException
        try {
            SystemUtilities.createTempDirectory(null);
            fail("Expected NullPointerException when prefix is null");
        } catch (NullPointerException expected) {
            // Expected path – nothing to do
        }
    }
}
