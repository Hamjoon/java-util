package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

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

        // Verify that passing a null prefix results in a NullPointerException (or IllegalArgumentException)
        try {
            SystemUtilities.createTempDirectory(null);
            fail("Expected NullPointerException or IllegalArgumentException when prefix is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
