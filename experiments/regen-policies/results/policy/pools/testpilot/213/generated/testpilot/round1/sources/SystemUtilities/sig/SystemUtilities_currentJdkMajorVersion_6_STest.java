package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_STest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Determine the expected major version from the java.version system property
        String javaVersion = System.getProperty("java.version");
        int expectedMajor = parseMajorVersion(javaVersion);

        // Call the method under test
        int actualMajor = SystemUtilities.currentJdkMajorVersion();

        // Verify that the method returns the same major version we derived
        assertEquals("The major JDK version reported by SystemUtilities does not match the parsed java.version property",
                     expectedMajor, actualMajor);

        // Additional sanity check: the major version should be a positive integer
        assertTrue("The major JDK version should be greater than zero", actualMajor > 0);
    }

    /**
     * Parses the major version number from a java.version string.
     * Handles both legacy (1.x) and modern (9+) version formats.
     *
     * @param version the java.version system property value
     * @return the major version as an int, or -1 if it cannot be determined
     */
    private static int parseMajorVersion(String version) {
        if (version == null) {
            return -1;
        }

        // Legacy format: 1.8.0_231, 1.7.0_80, etc.
        if (version.startsWith("1.")) {
            String[] parts = version.split("\\.");
            if (parts.length >= 2) {
                try {
                    return Integer.parseInt(parts[1]);
                } catch (NumberFormatException ignored) {
                }
            }
        } else {
            // Modern format: 9, 10.0.2, 11.0.9, 17.0.1, 21-ea, etc.
            StringBuilder sb = new StringBuilder();
            for (char c : version.toCharArray()) {
                if (Character.isDigit(c)) {
                    sb.append(c);
                } else {
                    break; // stop at first non‑digit (e.g., '-', '+')
                }
            }
            if (sb.length() > 0) {
                try {
                    return Integer.parseInt(sb.toString());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        // Fallback if parsing fails
        return -1;
    }
}
