package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * <p>
 * The original test tried to simulate different Java versions by changing the
 * {@code java.version} system property.  {@code SystemUtilities} caches the
 * version string in static final fields at class‑initialisation time, so
 * mutating the system property after the class has been loaded has no effect.
 * <p>
 * This fixed test uses reflection to overwrite the cached fields inside
 * {@code SystemUtilities} so that each scenario can supply its own version
 * string.  The helper method {@code setCachedJavaVersion(String)} updates both
 * the cached version string and the parsed integer array that {@code
 * isJavaVersionAtLeast} relies on.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SUTest {

    /**
     * Overwrites the static final fields {@code JAVA_VERSION} and
     * {@code JAVA_VERSION_ARRAY} inside {@link SystemUtilities} with the
     * supplied version string.  This forces {@code isJavaVersionAtLeast} to
     * operate on the simulated version.
     *
     * @param version the value to set as {@code java.version}
     * @throws Exception if reflection fails
     */
    private static void setCachedJavaVersion(String version) throws Exception {
        // --- Update the cached version string (JAVA_VERSION) -----------------
        Field versionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        versionField.setAccessible(true);
        // remove the final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(versionField, versionField.getModifiers() & ~Modifier.FINAL);
        versionField.set(null, version);

        // --- Re‑compute and update the parsed version array (JAVA_VERSION_ARRAY) ---
        // The parsing method is private; invoke it via reflection.
        Method parseMethod = SystemUtilities.class.getDeclaredMethod("parseJavaVersion", String.class);
        parseMethod.setAccessible(true);
        int[] parsed = (int[]) parseMethod.invoke(null, version);

        Field arrayField = SystemUtilities.class.getDeclaredField("JAVA_VERSION_ARRAY");
        arrayField.setAccessible(true);
        modifiersField.setInt(arrayField, arrayField.getModifiers() & ~Modifier.FINAL);
        arrayField.set(null, parsed);
    }

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Preserve the original java.version value so we can restore it later.
        String originalVersion = System.getProperty("java.version");

        try {
            // ---- Scenario 1: Modern version string (e.g., Java 11) ----
            setCachedJavaVersion("11.0.2");
            assertTrue("Java 11.0.2 should be >= 11.0",
                    SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertFalse("Java 11.0.2 should be < 12.0",
                    SystemUtilities.isJavaVersionAtLeast(12, 0));

            // ---- Scenario 2: Legacy version string (Java 8) ----
            setCachedJavaVersion("1.8.0_271");
            // Legacy format reports major 1, minor 8 → interpreted as Java 8
            assertTrue("Java 1.8.0_271 should be >= 8.0",
                    SystemUtilities.isJavaVersionAtLeast(8, 0));
            // Should be less than Java 9
            assertFalse("Java 1.8.0_271 should be < 9.0",
                    SystemUtilities.isJavaVersionAtLeast(9, 0));

            // ---- Scenario 3: Edge of minor version (e.g., Java 9.0) ----
            setCachedJavaVersion("9.0.4");
            assertTrue("Java 9.0.4 should be >= 9.0",
                    SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 9.0.4 should be < 10.0",
                    SystemUtilities.isJavaVersionAtLeast(10, 0));

            // ---- Scenario 4: Higher minor version within same major (e.g., 11.2) ----
            setCachedJavaVersion("11.2.5");
            assertTrue("Java 11.2.5 should be >= 11.1",
                    SystemUtilities.isJavaVersionAtLeast(11, 1));
            assertFalse("Java 11.2.5 should be < 12.0",
                    SystemUtilities.isJavaVersionAtLeast(12, 0));

        } finally {
            // Restore the original java.version property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
                // Also restore the cached fields to reflect the real runtime version.
                setCachedJavaVersion(originalVersion);
            } else {
                System.clearProperty("java.version");
                // When the property was originally absent, we simply clear the cache
                // by re‑initialising it with the current (now absent) value.
                setCachedJavaVersion(System.getProperty("java.version"));
            }
        }
    }
}
