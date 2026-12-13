package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SDUTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Obtain the java.version system property that the JDK reports.
        String javaVersion = System.getProperty("java.version");
        assertNotNull("java.version system property must be set", javaVersion);

        // Compute the expected major version using the same rules that SystemUtilities uses.
        // For legacy versions like "1.8.0_271" the major version is the second component (8).
        // For modern versions like "11.0.9" or "17.0.2" the major version is the first component.
        int expectedMajor;
        if (javaVersion.startsWith("1.")) {
            // Split on '.' and take the second token.
            String[] parts = javaVersion.split("\\.");
            // Guard against malformed strings.
            assertTrue("Unexpected java.version format: " + javaVersion, parts.length > 1);
            expectedMajor = Integer.parseInt(parts[1]);
        } else {
            // Split on '.' and take the first token.
            String[] parts = javaVersion.split("\\.");
            assertTrue("Unexpected java.version format: " + javaVersion, parts.length > 0);
            // Some JDK builds may include a dash (e.g., "20-ea"), strip non‑digit suffix.
            String majorPart = parts[0].replaceAll("[^0-9].*$", "");
            expectedMajor = Integer.parseInt(majorPart);
        }

        // Call the method under test.
        int actualMajor = SystemUtilities.currentJdkMajorVersion();

        // Verify that the method returns the expected major version.
        assertEquals("SystemUtilities.currentJdkMajorVersion() should match parsed java.version",
                     expectedMajor, actualMajor);
    }
}
