package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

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
        // The implementation of System.getenv() on modern JDKs is backed by
        // java.lang.ProcessEnvironment. It holds two mutable maps:
        //   - theEnvironment (case‑sensitive)
        //   - theCaseInsensitiveEnvironment (used on Windows)
        // We modify both maps via reflection so that subsequent calls to
        // System.getenv() see the updated values.
        Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");

        // theEnvironment
        Field theEnvField = peClass.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> theEnv = (Map<String, String>) theEnvField.get(null);

        // theCaseInsensitiveEnvironment (may not exist on non‑Windows platforms)
        Map<String, String> theCaseInsensitiveEnv = null;
        try {
            Field ciEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            theCaseInsensitiveEnv = (Map<String, String>) ciEnvField.get(null);
        } catch (NoSuchFieldException ignored) {
            // Not a Windows JVM – ignore.
        }

        if (value == null) {
            theEnv.remove(key);
            if (theCaseInsensitiveEnv != null) {
                theCaseInsensitiveEnv.remove(key);
            }
        } else {
            theEnv.put(key, value);
            if (theCaseInsensitiveEnv != null) {
                theCaseInsensitiveEnv.put(key, value);
            }
        }

        // Additionally, the map returned by System.getenv() is an unmodifiable
        // wrapper around the mutable map. Some JDK versions cache the wrapper,
        // so we also update its internal "m" field if present.
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();
        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            Field mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Map<String, String> mutable = (Map<String, String>) mField.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
        }
    }
}
