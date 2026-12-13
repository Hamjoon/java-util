package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * The test manipulates the private static {@code JAVA_VERSION} field via reflection
 * to simulate different runtime Java versions.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SBTest {

    /**
     * Sets the private static final {@code JAVA_VERSION} field of {@link SystemUtilities}
     * to the supplied value, bypassing the {@code final} modifier via reflection.
     *
     * @param version the version string to inject (e.g. "1.8", "11.0", "9")
     */
    private static void setJavaVersion(String version) {
        try {
            Field field = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
            field.setAccessible(true);

            // Remove the final modifier (required for JDK 8+)
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

            field.set(null, version);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testIsJavaVersionAtLeast() {
        // Helper that temporarily sets the version, runs the test code, then restores the original value.
        BiConsumer<String, Runnable> withVersion = (version, runnable) -> {
            // Save original value so we can restore it after the test block
            String original;
            try {
                Field f = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
                f.setAccessible(true);
                original = (String) f.get(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            try {
                setJavaVersion(version);
                runnable.run();
            } finally {
                // Restore original value to avoid side‑effects for subsequent tests
                setJavaVersion(original);
            }
        };

        // 1.8 scenario
        withVersion.accept("1.8", () -> {
            assertTrue("1.8 should be >= 1.7", SystemUtilities.isJavaVersionAtLeast(1, 7));
            assertTrue("1.8 should be >= 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertFalse("1.8 should NOT be >= 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
        });

        // 11.0 scenario (modern Java version where major > 9)
        withVersion.accept("11.0", () -> {
            assertTrue("11.0 should be >= 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertTrue("11.0 should be >= 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertTrue("11.0 should be >= 10.5", SystemUtilities.isJavaVersionAtLeast(10, 5));
            assertFalse("11.0 should NOT be >= 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));
        });

        // Edge case: only major version present (e.g., "9")
        withVersion.accept("9", () -> {
            assertTrue("9 should be >= 8.0", SystemUtilities.isJavaVersionAtLeast(8, 0));
            assertTrue("9 should be >= 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));
            assertFalse("9 should NOT be >= 9.1", SystemUtilities.isJavaVersionAtLeast(9, 1));
        });
    }
}
