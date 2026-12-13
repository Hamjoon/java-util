package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * <p>
 * The method relies on the private static {@code JAVA_VERSION} field. This test
 * uses {@link java.lang.invoke.VarHandle} to inject different version strings
 * and verifies the comparison logic.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SBUTest {

    /**
     * Sets the private static final {@code JAVA_VERSION} field in {@link SystemUtilities}
     * using a {@link VarHandle}. This works on all supported Java versions without
     * needing to access the non‑existent {@code modifiers} field.
     *
     * @param version the version string to inject
     * @throws Throwable if the reflective operation fails
     */
    private static void setJavaVersion(String version) throws Throwable {
        // Obtain a VarHandle for the static final field "JAVA_VERSION"
        VarHandle JAVA_VERSION_HANDLE = MethodHandles.privateLookupIn(
                SystemUtilities.class,
                MethodHandles.lookup()
        ).findStaticVarHandle(SystemUtilities.class, "JAVA_VERSION", String.class);

        // Set the field value (VarHandle bypasses the final modifier)
        JAVA_VERSION_HANDLE.set(version);
    }

    @Test
    public void testIsJavaVersionAtLeast() throws Throwable {
        // ---- Test with a modern version (11.0) ----
        setJavaVersion("11.0.2");
        assertTrue("11.0.2 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
        assertTrue("11.0.2 should be at least 10.5", SystemUtilities.isJavaVersionAtLeast(10, 5));
        assertFalse("11.0.2 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

        // ---- Test with an older version (1.8) ----
        setJavaVersion("1.8.0_271");
        assertTrue("1.8.0_271 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
        assertFalse("1.8.0_271 should not be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));

        // ---- Test edge cases: missing minor component ----
        setJavaVersion("15");
        assertTrue("15 should be at least 15.0", SystemUtilities.isJavaVersionAtLeast(15, 0));
        assertFalse("15 should not be at least 15.1", SystemUtilities.isJavaVersionAtLeast(15, 1));
    }
}
