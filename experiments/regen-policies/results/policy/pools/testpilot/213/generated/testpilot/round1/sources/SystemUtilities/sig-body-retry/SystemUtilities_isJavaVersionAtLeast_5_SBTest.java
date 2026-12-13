package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * The test temporarily overrides the private static {@code JAVA_VERSION} field
 * to a known value so that the behavior can be verified deterministically.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SBTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Save the original value so we can restore it after the test.
        Field versionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        versionField.setAccessible(true);
        String originalVersion = (String) versionField.get(null);

        // Obtain a VarHandle that can modify the static final field in a safe way
        // (works on Java 9+ without relying on the non‑existent "modifiers" field).
        VarHandle javaVersionHandle = MethodHandles.privateLookupIn(
                SystemUtilities.class,
                MethodHandles.lookup()
        ).findStaticVarHandle(SystemUtilities.class, "JAVA_VERSION", String.class);

        try {
            // Set a known Java version string.
            javaVersionHandle.set("11.0");

            // 1. Major version higher than required → true
            assertTrue("11.0 should be at least 10.0", SystemUtilities.isJavaVersionAtLeast(10, 0));

            // 2. Same major, required minor lower → true
            assertTrue("11.0 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));

            // 3. Same major, required minor higher → false
            assertFalse("11.0 should NOT be at least 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));

            // 4. Required major higher → false
            assertFalse("11.0 should NOT be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

            // 5. Edge case: missing minor part in version string (e.g., "9")
            javaVersionHandle.set("9");
            assertTrue("9 should be at least 8.0", SystemUtilities.isJavaVersionAtLeast(8, 0));
            assertFalse("9 should NOT be at least 9.1", SystemUtilities.isJavaVersionAtLeast(9, 1));
        } finally {
            // Restore the original version string to avoid side‑effects for other tests.
            javaVersionHandle.set(originalVersion);
        }
    }
}
