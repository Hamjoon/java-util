package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * The test manipulates the process environment variable {@code TZ}
 * via reflection to verify both the overridden and default behaviours.
 */
public class SystemUtilities_getSystemTimeZone_8_SBUTest {

    /**
     * Verifies that {@code SystemUtilities.getSystemTimeZone()} returns the
     * timezone indicated by the {@code TZ} environment variable when it is set,
     * and falls back to {@code TimeZone.getDefault()} when it is absent.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -----------------------------------------------------------------
            // Scenario 1: TZ is set to a known value ("UTC").
            // -----------------------------------------------------------------
            setEnv("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertEquals("When TZ is set, the returned TimeZone should match the TZ value.",
                         TimeZone.getTimeZone("UTC"), tzFromEnv);

            // -----------------------------------------------------------------
            // Scenario 2: TZ is cleared (not present).
            // -----------------------------------------------------------------
            setEnv("TZ", null);
            TimeZone tzDefault = SystemUtilities.getSystemTimeZone();
            assertEquals("When TZ is not set, the returned TimeZone should be the JVM default.",
                         TimeZone.getDefault(), tzDefault);
        } finally {
            // Restore the original TZ environment variable (or clear it if it was absent).
            if (originalTz != null) {
                setEnv("TZ", originalTz);
            } else {
                setEnv("TZ", null);
            }
        }
    }

    /**
     * Mutates the process environment map to add, replace, or remove a variable.
     *
     * @param key   the environment variable name
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable wrapper around the
        // actual mutable environment map. We obtain the underlying mutable map via reflection.
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For the typical JDK implementation the underlying map is stored in a field named "m".
        Field mField = envClass.getDeclaredField("m");
        mField.setAccessible(true);
        Map<String, String> mutableEnv = (Map<String, String>) mField.get(env);

        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
    }
}
