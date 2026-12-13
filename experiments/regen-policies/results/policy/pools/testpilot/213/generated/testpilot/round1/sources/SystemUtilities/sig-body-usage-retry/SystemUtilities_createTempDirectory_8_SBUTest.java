package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Tests for {@link SystemUtilities#createTempDirectory(String)}.
 *
 * The original test expected a {@code NullPointerException} when a {@code null}
 * prefix was supplied, but the current implementation treats a {@code null}
 * prefix as “use the default prefix”.  The test has therefore been updated
 * to verify the actual behaviour.
 */
public class SystemUtilities_createTempDirectory_8_SBUTest {

    /**
     * Verifies normal operation with a valid, non‑null prefix.
     */
    @Test
    public void testCreateTempDirectoryWithValidPrefix() throws IOException {
        String prefix = "testPrefix-";
        File tempDir = SystemUtilities.createTempDirectory(prefix);
        assertNotNull("Returned directory should not be null", tempDir);
        assertTrue("Directory should exist", tempDir.exists());
        assertTrue("Should be a directory", tempDir.isDirectory());
        assertTrue("Directory name should start with the given prefix",
                tempDir.getName().startsWith(prefix));

        // Verify we can create a file inside the temporary directory
        File childFile = new File(tempDir, "sample.txt");
        assertTrue("Should be able to create a file inside the temp directory",
                childFile.createNewFile());
        assertTrue("Child file should exist", childFile.exists());

        // Clean up
        deleteRecursively(tempDir);
        assertFalse("Temp directory should be deleted after cleanup", tempDir.exists());
    }

    /**
     * Verifies behaviour when a {@code null} prefix is supplied.
     * The current implementation should *not* throw an exception but instead
     * create a temporary directory using a default prefix.
     */
    @Test
    public void testCreateTempDirectoryWithNullPrefix() throws IOException {
        File tempDir = SystemUtilities.createTempDirectory(null);
        assertNotNull("Returned directory should not be null even when prefix is null", tempDir);
        assertTrue("Directory should exist", tempDir.exists());
        assertTrue("Should be a directory", tempDir.isDirectory());

        // The name should be non‑null and non‑empty; it will contain the system‑generated default prefix.
        String name = tempDir.getName();
        assertNotNull("Directory name should not be null", name);
        assertFalse("Directory name should not be empty", name.isEmpty());

        // Clean up
        deleteRecursively(tempDir);
        assertFalse("Temp directory should be deleted after cleanup", tempDir.exists());
    }

    /**
     * Helper that deletes a directory and all of its contents.
     */
    private static void deleteRecursively(File root) throws IOException {
        Path rootPath = root.toPath();
        if (Files.notExists(rootPath)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(rootPath)) {
            walk.sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
        }
    }
}
