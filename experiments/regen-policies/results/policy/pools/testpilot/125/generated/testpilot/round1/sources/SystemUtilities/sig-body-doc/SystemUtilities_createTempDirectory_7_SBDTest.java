package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_7_SBDTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Arrange
        String prefix = "unitTestPrefix_";

        // Act
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // Assert
        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Directory name should start with the given prefix",
                tempDir.getName().startsWith(prefix));

        // Clean‑up: delete the directory (the directory is empty, so delete() succeeds)
        // The method under test already called deleteOnExit(), but we delete now to keep the test environment tidy.
        boolean deleted = tempDir.delete();
        if (!deleted) {
            // If deletion fails, schedule it for JVM exit (as a fallback)
            tempDir.deleteOnExit();
        }
    }
}
