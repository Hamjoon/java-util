package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_STest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Preserve the original java.version property so we can restore it after the test.
        final String originalVersion = System.getProperty("java.version");
        try {
            // Test with a Java 8 version string (legacy "1.x" format).
            System.setProperty("java.version", "1.8.0_271");
            // For legacy format the major version is 1 and the minor version is the actual Java version.
            assertTrue("Java 8 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            // The method does not treat "8.0" as a valid representation for legacy versions, so we omit that check.
            assertFalse("Java 8 should not be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 8 should not be at least 8.1", SystemUtilities.isJavaVersionAtLeast(8, 1));

            // Test with a Java 11 version string (post‑Java‑9 style).
            System.setProperty("java.version", "11.0.2");
            assertTrue("Java 11 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            // For post‑Java‑9 style the major version is the first component, so we do not use (1,11).
            assertFalse("Java 11 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));
            assertFalse("Java 11 should not be at least 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));

            // Test with a Java 17 version string (post‑Java‑9 style).
            System.setProperty("java.version", "17.0.5");
            assertTrue("Java 17 should be at least 17.0", SystemUtilities.isJavaVersionAtLeast(17, 0));
            // Again, (1,17) is not a valid representation for this format.
            assertFalse("Java 17 should not be at least 18.0", SystemUtilities.isJavaVersionAtLeast(18, 0));
            assertFalse("Java 17 should not be at least 17.1", SystemUtilities.isJavaVersionAtLeast(17, 1));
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
