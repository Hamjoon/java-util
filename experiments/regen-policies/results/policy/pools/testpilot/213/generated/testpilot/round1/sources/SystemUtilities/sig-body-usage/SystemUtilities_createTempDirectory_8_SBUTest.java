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

public class SystemUtilities_createTempDirectory_8_SBUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Verify normal operation with a valid prefix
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

        // Verify that passing a null prefix results in a NullPointerException
        try {
            SystemUtilities.createTempDirectory(null);
            fail("Expected NullPointerException when prefix is null");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Cleanup: delete the temporary directory and its contents
        // (deleteOnExit will also attempt deletion, but we clean up now to keep the test environment tidy)
        Path dirPath = tempDir.toPath();
        try (Stream<Path> walk = Files.walk(dirPath)) {
            walk.sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
        }
        assertFalse("Temp directory should be deleted after cleanup", dirPath.toFile().exists());
    }
}
