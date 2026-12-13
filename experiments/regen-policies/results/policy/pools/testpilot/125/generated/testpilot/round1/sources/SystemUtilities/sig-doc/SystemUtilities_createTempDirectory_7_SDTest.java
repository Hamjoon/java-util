package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_7_SDTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Arrange
        String prefix = "testPrefix_";

        // Act
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        // Assert basic properties
        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Temp directory name should start with the given prefix",
                tempDir.getName().startsWith(prefix));

        // Verify we can write into the directory
        File child = new File(tempDir, "child.txt");
        try (FileWriter writer = new FileWriter(child)) {
            writer.write("temporary data");
        }
        assertTrue("File created inside temp directory should exist", child.exists());

        // Clean‑up (the directory is also scheduled for deletion on JVM exit,
        // but we delete it now to keep the test environment tidy)
        assertTrue("Child file should be deletable", child.delete());
        assertTrue("Temp directory should be deletable", tempDir.delete());
    }
}
