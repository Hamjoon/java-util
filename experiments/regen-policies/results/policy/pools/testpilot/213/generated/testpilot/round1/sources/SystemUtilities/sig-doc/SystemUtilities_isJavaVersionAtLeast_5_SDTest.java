package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SDTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Determine the current Java specification version (e.g., "1.8", "9", "11")
        String specVersion = System.getProperty("java.specification.version");
        assertNotNull("java.specification.version should be defined", specVersion);

        int currentMajor;
        // Java 9+ reports a single number, Java 8 and earlier report "1.x"
        if (specVersion.startsWith("1.")) {
            // e.g., "1.8" -> major = 8
            currentMajor = Integer.parseInt(specVersion.substring(2));
        } else {
            // e.g., "11" -> major = 11
            currentMajor = Integer.parseInt(specVersion);
        }

        // The method under test should report true for the current major version (minor 0)
        assertTrue("Current Java version should be reported as at least itself",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, 0));

        // It should also report true for any lower major version
        assertTrue("Lower Java version should be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0));

        // And it should report false for a version higher than the current one
        assertFalse("Higher Java version should not be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0));
    }
}
