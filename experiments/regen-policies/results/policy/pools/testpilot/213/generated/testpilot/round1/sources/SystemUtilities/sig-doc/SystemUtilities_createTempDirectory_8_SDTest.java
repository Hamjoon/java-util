package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_8_SDTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        final String prefix = "testPrefix_";
        File tempDir = null;
        File innerFile = null;
        try {
            // Invoke the method under test
            tempDir = SystemUtilities.createTempDirectory(prefix);

            // Basic assertions about the returned File
            assertNotNull("Returned directory should not be null", tempDir);
            assertTrue("Directory should exist", tempDir.exists());
            assertTrue("Returned File should be a directory", tempDir.isDirectory());
            assertTrue("Directory name should start with the supplied prefix",
                    tempDir.getName().startsWith(prefix));

            // Verify that we can write into the directory
            innerFile = new File(tempDir, "inner.txt");
            assertTrue("Should be able to create a file inside the temp directory",
                    innerFile.createNewFile());
            assertTrue("Inner file should exist after creation", innerFile.exists());

        } finally {
            // Clean‑up: delete the inner file and the temporary directory.
            if (innerFile != null && innerFile.exists()) {
                innerFile.delete();
            }
            if (tempDir != null && tempDir.exists()) {
                // Deleting the directory after its contents have been removed.
                tempDir.delete();
            }
        }
    }
}
