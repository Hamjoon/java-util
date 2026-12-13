package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_8_SBTest {

    /**
     * Verifies that {@code SystemUtilities.getSystemTimeZone()} returns the TimeZone
     * indicated by the {@code TZ} environment variable when it is present, and falls back
     * to {@code TimeZone.getDefault()} when the variable is absent.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original environment value (may be {@code null})
        String originalTz = System.getenv("TZ");

        try {
            // ---- Scenario 1: TZ is set -------------------------------------------------
            setEnv("TZ", "UTC");                     // set TZ to a known value
            TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
            TimeZone expectedTz = TimeZone.getTimeZone("UTC");
            assertNotNull("Returned TimeZone must not be null", tzFromMethod);
            assertEquals("When TZ is set, the returned TimeZone should match the TZ value",
                         expectedTz.getID(), tzFromMethod.getID());

            // ---- Scenario 2: TZ is not set ---------------------------------------------
            setEnv("TZ", null);                      // remove TZ from the environment
            TimeZone tzFromMethod2 = SystemUtilities.getSystemTimeZone();
            TimeZone defaultTz = TimeZone.getDefault();
            assertNotNull("Returned TimeZone must not be null", tzFromMethod2);
            assertEquals("When TZ is absent, the returned TimeZone should be the default",
                         defaultTz.getID(), tzFromMethod2.getID());
        } finally {
            // Restore the original environment state
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Modifies the process environment map via reflection.
     *
     * <p>This implementation works on JDK 8 as well as on JDK 9+ without requiring
     * {@code --add-opens}. It directly accesses the internal {@code ProcessEnvironment}
     * maps rather than trying to unwrap the {@code Collections$UnmodifiableMap}
     * returned by {@link System#getenv()}.</p>
     *
     * @param key   the environment variable name
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable view.
        // The real, mutable maps live inside java.lang.ProcessEnvironment.
        Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");

        // theEnvironment – case‑sensitive map (used on Unix‑like systems)
        Field theEnvField = peClass.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> theEnv = (Map<String, String>) theEnvField.get(null);
        modifyMap(theEnv, key, value);

        // theCaseInsensitiveEnvironment – case‑insensitive map (used on Windows)
        try {
            Field ciEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            modifyMap(ciEnv, key, value);
        } catch (NoSuchFieldException ignored) {
            // Not running on Windows – nothing to do.
        }
    }

    private static void modifyMap(Map<String, String> map, String key, String value) {
        if (value == null) {
            map.remove(key);
        } else {
            map.put(key, value);
        }
    }
}
