package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_STest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Determine the current Java version as the SystemUtilities implementation would.
        String javaVersion = System.getProperty("java.version");
        int[] current = parseJavaVersion(javaVersion);
        int curMajor = current[0];
        int curMinor = current[1];

        // The method must return true for the exact current version.
        assertTrue("Current version should be reported as at least itself",
                SystemUtilities.isJavaVersionAtLeast(curMajor, curMinor));

        // It must return false for a version that is definitely higher (next major version).
        assertFalse("Next major version should not be reported as at least current",
                SystemUtilities.isJavaVersionAtLeast(curMajor + 1, 0));

        // If the current minor version is not the maximum possible, test a higher minor version.
        // (We use 99 as a safe upper bound; Java versions never reach that.)
        if (curMinor < 99) {
            assertFalse("Higher minor version of the same major should not be reported as at least current",
                    SystemUtilities.isJavaVersionAtLeast(curMajor, curMinor + 1));
        }
    }

    /**
     * Parses a java.version string into a two‑element int array: [major, minor].
     * Handles legacy "1.x" version strings as well as modern "9", "11.0.13", etc.
     */
    private int[] parseJavaVersion(String version) {
        // Split on dot, underscore or dash – all characters that appear in typical version strings.
        String[] parts = version.split("[._-]");
        int major = 0;
        int minor = 0;
        try {
            major = Integer.parseInt(parts[0]);
        } catch (NumberFormatException ignored) {
        }
        if (parts.length > 1) {
            try {
                minor = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        // For legacy Java 8 and earlier the version string starts with "1."
        // e.g., "1.8.0_231" → major=1, minor=8 (which is what SystemUtilities expects).
        // For Java 9+ the first component is the actual major version.
        return new int[]{major, minor};
    }
}
