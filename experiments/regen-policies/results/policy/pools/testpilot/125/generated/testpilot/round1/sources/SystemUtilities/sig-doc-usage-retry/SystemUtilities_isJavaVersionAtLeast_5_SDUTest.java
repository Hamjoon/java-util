package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SDUTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Preserve the original java.version system property so we can restore it later.
        String originalVersion = System.getProperty("java.version");

        try {
            // ----- Scenario 1: Java 8 style version string -----
            System.setProperty("java.version", "1.8.0_271");
            // For legacy version strings the major part is the first token (1) and the
            // minor part is the second token (8).  Therefore we test against (1,8).
            assertTrue("Java 1.8 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            // 1.8 is not at least 1.9
            assertFalse("Java 1.8 should not be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
            // 1.8 is not at least 9.0 (different major version)
            assertFalse("Java 1.8 should not be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));

            // ----- Scenario 2: Java 11 style version string -----
            System.setProperty("java.version", "11.0.2");
            assertTrue("Java 11.0 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertTrue("Java 11.0 should be at least 10.5", SystemUtilities.isJavaVersionAtLeast(10, 5));
            assertFalse("Java 11.0 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));
            // Minor version check – 11.0 is not at least 11.1
            assertFalse("Java 11.0 should not be at least 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));

            // ----- Scenario 3: Java 9 (no minor part) -----
            System.setProperty("java.version", "9");
            assertTrue("Java 9 should be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 9 should not be at least 10.0", SystemUtilities.isJavaVersionAtLeast(10, 0));

            // ----- Scenario 4: Future version with patch -----
            System.setProperty("java.version", "17.0.1");
            assertTrue("Java 17.0 should be at least 17.0", SystemUtilities.isJavaVersionAtLeast(17, 0));
            assertFalse("Java 17.0 should not be at least 18.0", SystemUtilities.isJavaVersionAtLeast(18, 0));
            // Minor version check – 17.0 is not at least 17.1
            assertFalse("Java 17.0 should not be at least 17.1", SystemUtilities.isJavaVersionAtLeast(17, 1));

        } finally {
            // Restore the original java.version property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
