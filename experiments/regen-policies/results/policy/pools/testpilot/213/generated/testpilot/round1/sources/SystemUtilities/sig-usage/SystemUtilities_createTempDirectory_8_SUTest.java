package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SystemUtilities_createTempDirectory_8_SUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        String prefix = "testPrefix-";
        File tempDir = SystemUtilities.createTempDirectory(prefix);
        try {
            // Verify the returned File object
            assertNotNull("Returned directory should not be null", tempDir);
            assertTrue("Directory should exist", tempDir.exists());
            assertTrue("Should be a directory", tempDir.isDirectory());

            // Verify the name starts with the supplied prefix
            assertThat("Directory name should start with prefix", tempDir.getName(),
                       Matchers.startsWith(prefix));

            // Verify the directory is initially empty
            String[] contents = tempDir.list();
            assertNotNull("Directory listing should not be null", contents);
            assertEquals("Directory should be empty", 0, contents.length);
        } finally {
            // Clean up the temporary directory recursively
            deleteRecursively(tempDir);
        }
    }

    private void deleteRecursively(File file) throws IOException {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        // Attempt to delete; fall back to NIO if needed
        if (!file.delete()) {
            Path path = file.toPath();
            Files.deleteIfExists(path);
        }
    }
}
