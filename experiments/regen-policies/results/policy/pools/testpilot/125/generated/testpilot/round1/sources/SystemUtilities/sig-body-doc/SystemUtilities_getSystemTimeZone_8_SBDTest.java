package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_8_SBDTest {

    /**
     * Verifies that {@code getSystemTimeZone()} prefers the {@code TZ} environment variable
     * when it is present and falls back to {@code TimeZone.getDefault()} otherwise.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -----------------------------------------------------------------
            // 1. When TZ is set, the method should return the corresponding zone.
            // -----------------------------------------------------------------
            setEnv("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertEquals("Expected the TZ environment variable to be honoured",
                         TimeZone.getTimeZone("UTC"), tzFromEnv);

            // -----------------------------------------------------------------
            // 2. When TZ is not set, the method should return the JVM default zone.
            // -----------------------------------------------------------------
            setEnv("TZ", null);
            TimeZone tzFromDefault = SystemUtilities.getSystemTimeZone();
            assertEquals("Expected fallback to TimeZone.getDefault() when TZ is absent",
                         TimeZone.getDefault(), tzFromDefault);
        } finally {
            // Restore the original environment (or clear it if it was originally absent).
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Utility that mutates the process environment map via reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is unmodifiable; obtain the underlying mutable map.
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For most JDKs the underlying map is stored in a field named "m".
        try {
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> mutableEnv = (Map<String, String>) m.get(env);
            if (value == null) {
                mutableEnv.remove(key);
            } else {
                mutableEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // On some JDKs (e.g., Windows) the map is stored differently; fall back to ProcessEnvironment.
        }

        // Windows uses a case‑insensitive map stored in ProcessEnvironment.theCaseInsensitiveEnvironment.
        try {
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // Not a Windows JDK or field not present – nothing more to do.
        }
    }
}
