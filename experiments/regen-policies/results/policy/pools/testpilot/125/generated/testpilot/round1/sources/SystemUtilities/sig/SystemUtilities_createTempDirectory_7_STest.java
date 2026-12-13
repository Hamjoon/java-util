package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_7_STest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Arrange
        String prefix = "testPrefix_";

        // Act
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // Assert
        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Directory name should start with the supplied prefix",
                tempDir.getName().startsWith(prefix));

        // Clean‑up: delete the temporary directory.
        // The directory is empty, so a simple delete() is sufficient.
        boolean deleted = tempDir.delete();
        assertTrue("Temp directory should be deletable after test", deleted);
    }
}
