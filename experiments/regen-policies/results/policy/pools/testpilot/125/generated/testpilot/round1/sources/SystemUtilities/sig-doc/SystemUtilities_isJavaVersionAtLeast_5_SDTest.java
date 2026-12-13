package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SDTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Preserve the original java.version property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate an older Java version (Java 8) and verify the logic.
            System.setProperty("java.version", "1.8.0_292");
            assertTrue("Java 8 should be at least 1.7", SystemUtilities.isJavaVersionAtLeast(1, 7));
            assertTrue("Java 8 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertFalse("Java 8 should NOT be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
            assertFalse("Java 8 should NOT be at least 2.0", SystemUtilities.isJavaVersionAtLeast(2, 0));

            // Simulate a newer Java version (Java 11) and verify the logic.
            System.setProperty("java.version", "11.0.12");
            assertTrue("Java 11 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertTrue("Java 11 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertFalse("Java 11 should NOT be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

            // Edge case: exact match on major and minor.
            System.setProperty("java.version", "9.0.4");
            assertTrue("Java 9.0 should be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 9.0 should NOT be at least 9.1", SystemUtilities.isJavaVersionAtLeast(9, 1));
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
