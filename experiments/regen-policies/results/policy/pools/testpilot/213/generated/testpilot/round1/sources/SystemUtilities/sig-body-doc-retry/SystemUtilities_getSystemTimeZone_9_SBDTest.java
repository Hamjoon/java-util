package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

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
     * Mutates the process environment map via {@code sun.misc.Unsafe}.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     * @throws Exception if reflection fails
     */
    private static void setEnv(String key, String value) throws Exception {
        // Obtain Unsafe instance (bypasses module encapsulation).
        sun.misc.Unsafe unsafe = getUnsafe();

        // The internal class that holds the mutable environment maps.
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // ---- theEnvironment (used on most platforms) ----
        Field envField = pe.getDeclaredField("theEnvironment");
        @SuppressWarnings("unchecked")
        Map<String, String> env = (Map<String, String>) unsafe.getObject(pe,
                unsafe.staticFieldOffset(envField));

        if (value == null) {
            env.remove(key);
        } else {
            env.put(key, value);
        }

        // ---- theCaseInsensitiveEnvironment (Windows) ----
        try {
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) unsafe.getObject(pe,
                    unsafe.staticFieldOffset(ciEnvField));

            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Not a Windows platform – nothing to do.
        }
    }

    /**
     * Retrieves the {@code sun.misc.Unsafe} instance via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the field cannot be accessed
     */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
