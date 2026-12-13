package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_7_SDUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Arrange
        String prefix = "testPrefix-";

        // Act: create first temporary directory
        File firstDir = SystemUtilities.createTempDirectory(prefix);

        // Assert: directory is created, exists, is a directory and has the correct prefix
        assertNotNull("Returned File should not be null", firstDir);
        assertTrue("Directory should exist", firstDir.exists());
        assertTrue("File should be a directory", firstDir.isDirectory());
        assertTrue("Directory name should start with the given prefix",
                firstDir.getName().startsWith(prefix));

        // Act: create a second temporary directory with the same prefix
        File secondDir = SystemUtilities.createTempDirectory(prefix);

        // Assert: second directory is distinct from the first and also respects the prefix
        assertNotNull("Second returned File should not be null", secondDir);
        assertTrue("Second directory should exist", secondDir.exists());
        assertTrue("Second File should be a directory", secondDir.isDirectory());
        assertTrue("Second directory name should start with the given prefix",
                secondDir.getName().startsWith(prefix));
        assertNotEquals("Two calls should produce different directories",
                firstDir.getAbsolutePath(), secondDir.getAbsolutePath());

        // Cleanup: attempt to delete the temporary directories (they are also scheduled for deleteOnExit)
        // Deleting here keeps the test environment tidy and avoids side‑effects for subsequent tests.
        assertTrue("First temporary directory should be deletable", firstDir.delete());
        assertTrue("Second temporary directory should be deletable", secondDir.delete());
    }
}
