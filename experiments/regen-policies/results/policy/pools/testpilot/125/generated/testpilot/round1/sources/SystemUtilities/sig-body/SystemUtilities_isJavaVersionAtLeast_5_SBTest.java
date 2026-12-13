package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * The test manipulates the private static {@code JAVA_VERSION} field via reflection
 * to simulate different runtime Java versions.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SBTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Helper to set the private static JAVA_VERSION field
        java.util.function.BiConsumer<String, Runnable> withVersion = (version, runnable) -> {
            try {
                Field f = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
                f.setAccessible(true);
                f.set(null, version);
                runnable.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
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
