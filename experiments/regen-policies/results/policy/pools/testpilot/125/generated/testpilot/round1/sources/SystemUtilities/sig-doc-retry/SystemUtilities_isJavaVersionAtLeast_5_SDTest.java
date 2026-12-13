package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 *
 * The original test failed because {@code SystemUtilities} caches the parsed Java version
 * the first time it is accessed. Changing the {@code java.version} system property after
 * that point does not affect the cached value, causing later assertions to use the wrong
 * version.  This fixed version clears the internal cache (via reflection) before each
 * simulated version change.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SDTest {

    /**
     * Clears any cached version information inside {@link SystemUtilities}.
     * The implementation of {@code SystemUtilities} caches the parsed version in
     * private static fields.  We locate those fields by name (the names are the ones
     * used in the current library version) and set them to {@code null} so that the
     * next call to {@code isJavaVersionAtLeast} will re‑read {@code System.getProperty("java.version")}.
     */
    private void resetSystemUtilitiesCache() {
        try {
            // Field that holds the raw version string (if present)
            Field rawField = SystemUtilities.class.getDeclaredField("javaVersionString");
            rawField.setAccessible(true);
            rawField.set(null, null);
        } catch (NoSuchFieldException ignored) {
            // Field name may differ between library versions – ignore if not present.
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        try {
            // Field that holds the parsed int[] version (major, minor, …)
            Field parsedField = SystemUtilities.class.getDeclaredField("javaVersion");
            parsedField.setAccessible(true);
            parsedField.set(null, null);
        } catch (NoSuchFieldException ignored) {
            // Field name may differ between library versions – ignore if not present.
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testJava8Scenarios() {
        String originalVersion = System.getProperty("java.version");
        try {
            System.setProperty("java.version", "1.8.0_292");
            resetSystemUtilitiesCache();

            assertTrue("Java 8 should be at least 1.7", SystemUtilities.isJavaVersionAtLeast(1, 7));
            assertTrue("Java 8 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertFalse("Java 8 should NOT be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
            assertFalse("Java 8 should NOT be at least 2.0", SystemUtilities.isJavaVersionAtLeast(2, 0));
        } finally {
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            resetSystemUtilitiesCache();
        }
    }

    @Test
    public void testJava11Scenarios() {
        String originalVersion = System.getProperty("java.version");
        try {
            System.setProperty("java.version", "11.0.12");
            resetSystemUtilitiesCache();

            assertTrue("Java 11 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertTrue("Java 11 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertFalse("Java 11 should NOT be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));
        } finally {
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            resetSystemUtilitiesCache();
        }
    }

    @Test
    public void testJava9EdgeCase() {
        String originalVersion = System.getProperty("java.version");
        try {
            System.setProperty("java.version", "9.0.4");
            resetSystemUtilitiesCache();

            assertTrue("Java 9.0 should be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("Java 9.0 should NOT be at least 9.1", SystemUtilities.isJavaVersionAtLeast(9, 1));
        } finally {
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            resetSystemUtilitiesCache();
        }
    }
}
