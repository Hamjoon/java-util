package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SBDUTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Determine the current Java version as reported by the JVM
        String javaVersion = System.getProperty("java.version");
        String[] parts = javaVersion.split("\\.");
        // Java 9+ may use version strings like "9.0.1" or "11.0.12"
        // For simplicity we treat the first element as the major version
        int currentMajor = Integer.parseInt(parts[0]);
        int currentMinor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // The method should report true for the exact current version
        assertTrue("Current version should be reported as at least itself",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor));

        // The method should report true for any lower major version
        assertTrue("Any lower major version must be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0));

        // The method should report false for a higher major version
        assertFalse("A higher major version must be reported as not at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0));

        // If the current minor version is greater than 0, test the boundary around it
        if (currentMinor > 0) {
            // One minor version less should still be true
            assertTrue("Same major with lower minor should be true",
                    SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor - 1));
            // One minor version more should be false
            assertFalse("Same major with higher minor should be false",
                    SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor + 1));
        } else {
            // When minor is 0, a higher minor (1) should be false
            assertFalse("Same major with minor 1 should be false when current minor is 0",
                    SystemUtilities.isJavaVersionAtLeast(currentMajor, 1));
        }
    }
}
