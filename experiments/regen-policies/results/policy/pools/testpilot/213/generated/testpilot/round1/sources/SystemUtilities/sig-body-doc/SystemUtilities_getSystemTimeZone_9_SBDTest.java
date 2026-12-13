package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_9_SBDTest {

    /**
     * Verifies that {@code getSystemTimeZone()} prefers the {@code TZ} environment variable
     * when it is present and falls back to {@code TimeZone.getDefault()} when it is absent.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -----------------------------------------------------------------
            // Scenario 1: TZ environment variable is set – the method should
            // return the TimeZone identified by that value.
            // -----------------------------------------------------------------
            setEnv("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertEquals("UTC", tzFromEnv.getID());

            // -----------------------------------------------------------------
            // Scenario 2: TZ environment variable is removed – the method should
            // return the JVM default time zone.
            // -----------------------------------------------------------------
            setEnv("TZ", null);
            TimeZone expectedDefault = TimeZone.getDefault();
            TimeZone tzFromDefault = SystemUtilities.getSystemTimeZone();
            assertEquals(expectedDefault.getID(), tzFromDefault.getID());
        } finally {
            // Restore the original environment variable (or remove it if it was not set).
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Mutates the process environment map via reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     * @throws Exception if reflection fails
     */
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable wrapper around the real map.
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For the typical JDK implementation this is a java.util.Collections$UnmodifiableMap.
        // It contains a private field "m" that holds the underlying mutable map.
        Field field = envClass.getDeclaredField("m");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> mutableEnv = (Map<String, String>) field.get(env);

        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
    }
}
