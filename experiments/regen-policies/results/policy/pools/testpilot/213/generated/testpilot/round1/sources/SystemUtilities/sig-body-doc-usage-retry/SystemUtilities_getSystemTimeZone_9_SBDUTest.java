package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * The method first checks the environment variable {@code TZ};
 * if it is present it returns the corresponding {@link TimeZone},
 * otherwise it falls back to {@link TimeZone#getDefault()}.
 *
 * This test manipulates the process environment via {@link ProcessBuilder#environment()}
 * to verify both branches of the logic without using illegal reflective access.
 */
public class SystemUtilities_getSystemTimeZone_9_SBDUTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve original TZ value so we can restore it after the test
        String originalTz = System.getenv("TZ");

        try {
            // ---- Scenario 1: TZ environment variable is set ----
            setEnv("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should not be null when TZ is set", tzFromEnv);
            assertEquals("UTC", tzFromEnv.getID());

            // ---- Scenario 2: TZ environment variable is removed ----
            // Remove the variable (set to null) to force fallback to default
            setEnv("TZ", null);
            TimeZone tzDefault = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should not be null when TZ is absent", tzDefault);
            assertEquals(TimeZone.getDefault().getID(), tzDefault.getID());

        } finally {
            // Restore the original TZ value (or remove it if it was not set)
            if (originalTz != null) {
                setEnv("TZ", originalTz);
            } else {
                setEnv("TZ", null);
            }
        }
    }

    /**
     * Sets or removes an environment variable for the current process.
     * This uses {@link ProcessBuilder#environment()}, which returns a mutable
     * map that directly affects {@link System#getenv()} for the running JVM.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    private static void setEnv(String key, String value) {
        Map<String, String> env = new ProcessBuilder().environment();
        if (value == null) {
            env.remove(key);
        } else {
            env.put(key, value);
        }
    }
}
