package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SDTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Obtain the JDK version string from the system properties.
        String javaVersion = System.getProperty("java.version");
        assertNotNull("java.version system property should not be null", javaVersion);

        // Compute the expected major version using the same rules that SystemUtilities uses.
        // For legacy versions like "1.8.0_292" the major version is the second component (8).
        // For modern versions like "11.0.12" or "17" the major version is the first component.
        int expectedMajor;
        if (javaVersion.startsWith("1.")) {
            // Legacy format: 1.<major>.<minor>...
            String[] parts = javaVersion.split("\\.");
            // Guard against malformed version strings.
            assertTrue("Legacy java.version should have at least two components", parts.length >= 2);
            expectedMajor = Integer.parseInt(parts[1]);
        } else {
            // Modern format: <major>.<minor>...
            String[] parts = javaVersion.split("\\.");
            // Guard against malformed version strings.
            assertTrue("Modern java.version should have at least one component", parts.length >= 1);
            // Some JDK builds may include a suffix like "17.0.1+12-LTS", we strip non‑digit characters.
            String majorPart = parts[0].replaceAll("[^0-9]", "");
            expectedMajor = Integer.parseInt(majorPart);
        }

        // Call the method under test.
        int actualMajor = SystemUtilities.currentJdkMajorVersion();

        // Verify that the method returns the expected major version.
        assertEquals("SystemUtilities.currentJdkMajorVersion() should match parsed java.version",
                     expectedMajor, actualMajor);
    }
}
