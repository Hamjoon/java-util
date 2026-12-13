package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * The test temporarily overrides the {@code java.version} system property
 * to simulate different runtime versions. The original property value is
 * restored after the test to avoid side‑effects.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SUTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Preserve the original java.version value so we can restore it later.
        String originalVersion = System.getProperty("java.version");

        try {
            // ---- Scenario 1: Modern version string (e.g., Java 11) ----
            System.setProperty("java.version", "11.0.2");
            // 11.0.2 should be at least 11.0
            assertTrue("Java 11.0.2 should be >= 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            // 11.0.2 should NOT be at least 12.0
            assertFalse("Java 11.0.2 should be < 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

            // ---- Scenario 2: Legacy version string (Java 8) ----
            System.setProperty("java.version", "1.8.0_271");
            // Legacy format reports major 1, minor 8 → interpreted as Java 8
            assertTrue("Java 1.8.0_271 should be >= 8.0", SystemUtilities.isJavaVersionAtLeast(8, 0));
            // Should be less than Java 9
            assertFalse("Java 1.8.0_271 should be < 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));

            // ---- Scenario 3: Edge of minor version (e.g., Java 9.0) ----
            System.setProperty("java.version", "9.0.4");
            assertTrue("Java 9.0.4 should be >= 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 9.0.4 should be < 10.0", SystemUtilities.isJavaVersionAtLeast(10, 0));

            // ---- Scenario 4: Higher minor version within same major (e.g., 11.2) ----
            System.setProperty("java.version", "11.2.5");
            assertTrue("Java 11.2.5 should be >= 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));
            assertFalse("Java 11.2.5 should be < 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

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
