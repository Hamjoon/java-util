package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * The test adapts to the JDK version on which it is executed, so it
 * works on any Java version supported by the library.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SDUTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Obtain the current JDK major version from the utility itself.
        int currentMajor = SystemUtilities.currentJdkMajorVersion();

        // Derive the current minor version from the system property "java.version".
        // The format is usually "major.minor.patch" (e.g., "17.0.8").
        String javaVersion = System.getProperty("java.version");
        int currentMinor = 0; // default if parsing fails
        try {
            String[] parts = javaVersion.split("\\.");
            // For Java 9+ the version string may be "9.0.4" or "11.0.20"
            // For older JDKs (8 and below) the first part may be "1", second part the major.
            if (parts.length >= 2) {
                // If the first part is "1" (Java 8 and earlier) shift the index.
                int majorIndex = parts[0].equals("1") ? 1 : 0;
                int minorIndex = majorIndex + 1;
                if (parts.length > minorIndex) {
                    currentMinor = Integer.parseInt(parts[minorIndex]);
                }
            }
        } catch (Exception ignored) {
            // If anything goes wrong we keep currentMinor = 0 which is safe for the assertions below.
        }

        // 1. The current major/minor should be reported as at least itself.
        assertTrue("Current version should be at least itself",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor));

        // 2. A lower major version should always be reported as at least the current version.
        assertTrue("Lower major version should be considered at least the current version",
                SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0));

        // 3. A higher major version should be reported as NOT at least the current version.
        assertFalse("Higher major version should NOT be considered at least the current version",
                SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0));

        // 4. Same major, lower minor should be true.
        if (currentMinor > 0) {
            assertTrue("Same major with lower minor should be true",
                    SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor - 1));
        }

        // 5. Same major, higher minor should be false (if we can safely increase the minor).
        // Guard against overflow of the minor component (e.g., 0 -> 1 is always safe).
        assertFalse("Same major with higher minor should be false",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor + 1));
    }
}
