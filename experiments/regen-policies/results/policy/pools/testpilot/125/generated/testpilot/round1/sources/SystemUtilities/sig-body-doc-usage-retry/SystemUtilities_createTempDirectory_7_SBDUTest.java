package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class SystemUtilities_createTempDirectory_7_SBDUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Normal usage – a directory should be created with the given prefix
        String prefix = "testPrefix-";
        File tempDir = SystemUtilities.createTempDirectory(prefix);

        assertNotNull("Returned File should not be null", tempDir);
        assertTrue("Temp directory should exist", tempDir.exists());
        assertTrue("Temp directory should be a directory", tempDir.isDirectory());
        assertTrue("Directory name should start with the supplied prefix",
                tempDir.getName().startsWith(prefix));

        // Clean up the directory (deleteOnExit will also take care of it on JVM shutdown)
        assertTrue("Cleanup: temporary directory should be deletable", tempDir.delete());

        // Edge case – passing a null prefix should result in an exception (NPE or IAE depending on implementation)
        try {
            SystemUtilities.createTempDirectory(null);
            fail("Expected an exception when prefix is null");
        } catch (Exception e) {
            // Accept either NullPointerException or IllegalArgumentException as a valid outcome
            assertTrue("Expected NullPointerException or IllegalArgumentException",
                    e instanceof NullPointerException || e instanceof IllegalArgumentException);
        }
    }
}
