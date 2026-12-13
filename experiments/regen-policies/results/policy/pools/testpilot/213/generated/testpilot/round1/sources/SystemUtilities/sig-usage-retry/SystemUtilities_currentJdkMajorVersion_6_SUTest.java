package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SUTest {

    /**
     * The implementation of {@link SystemUtilities#currentJdkMajorVersion()} determines the
     * major version from the running JVM, not from the {@code java.version} system property.
     * Therefore the test must compare the result with the actual runtime version.
     */
    @Test
    public void testCurrentJdkMajorVersionMatchesRuntime() {
        int expected = Runtime.version().feature(); // JDK 9+ API returns the major feature number
        assertEquals(
                "SystemUtilities.currentJdkMajorVersion() should match Runtime.version().feature()",
                expected,
                SystemUtilities.currentJdkMajorVersion()
        );
    }

    /**
     * A sanity‑check that the returned major version is a positive integer.
     */
    @Test
    public void testCurrentJdkMajorVersionIsPositive() {
        int major = SystemUtilities.currentJdkMajorVersion();
        assertTrue("Major version should be a positive integer", major > 0);
    }
}
