package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Collections;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * The method first checks the environment variable {@code TZ};
 * if it is present it returns the corresponding {@link TimeZone},
 * otherwise it falls back to {@link TimeZone#getDefault()}.
 *
 * This test manipulates the process environment via reflection
 * to verify both branches of the logic.
 */
public class SystemUtilities_getSystemTimeZone_9_SBDUTest {

    @Test
    public void testGetSystemTimeZone() throws Exception {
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
     * This uses reflection to modify the internal unmodifiable map that backs
     * {@link System#getenv()} on Oracle/OpenJDK JVMs.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the environment map from the ProcessEnvironment class (JDK internal)
        Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvField = peClass.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvField.get(null);

        if (value == null) {
            env.remove(key);
        } else {
            env.put(key, value);
        }

        // For Windows, there is a case‑insensitive map as well
        try {
            Field theCaseInsensitiveEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvField.setAccessible(true);
            Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvField.get(null);
            if (value == null) {
                cienv.remove(key);
            } else {
                cienv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Not Windows – ignore
        }

        // On newer Java versions (post‑JDK 9) the above fields may not exist.
        // As a fallback, modify the unmodifiable map returned by System.getenv().
        try {
            Map<String, String> unmodifiable = System.getenv();
            Field m = unmodifiable.getClass().getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> modifiable = (Map<String, String>) m.get(unmodifiable);
            if (value == null) {
                modifiable.remove(key);
            } else {
                modifiable.put(key, value);
            }
        } catch (Throwable ignored) {
            // If we cannot modify, the test will still run on most common JDKs.
        }
    }
}
