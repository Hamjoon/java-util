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
 * via reflection to verify both code paths:
 * <ul>
 *   <li>When {@code TZ} is set, the returned TimeZone should correspond to that value.</li>
 *   <li>When {@code TZ} is absent, the returned TimeZone should be the JVM default.</li>
 * </ul>
 */
public class SystemUtilities_getSystemTimeZone_8_SBDUTest {

    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve original TZ value so we can restore it after the test.
        String originalTz = System.getenv("TZ");

        try {
            // -----------------------------------------------------------------
            // 1) Verify behavior when TZ environment variable is set.
            // -----------------------------------------------------------------
            // Set TZ to a known value ("UTC") using reflection hack.
            setEnv("TZ", "UTC");

            TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
            TimeZone expectedTz = TimeZone.getTimeZone("UTC");

            // TimeZone#getID may return a normalized ID (e.g., "UTC" or "GMT").
            // Compare IDs to ensure they represent the same zone.
            assertEquals("When TZ is set, the returned TimeZone should match the TZ value.",
                         expectedTz.getID(), tzFromMethod.getID());

            // -----------------------------------------------------------------
            // 2) Verify behavior when TZ environment variable is absent.
            // -----------------------------------------------------------------
            // Remove TZ from the environment.
            setEnv("TZ", null);

            TimeZone tzWhenMissing = SystemUtilities.getSystemTimeZone();
            TimeZone defaultTz = TimeZone.getDefault();

            assertEquals("When TZ is not set, the returned TimeZone should be the JVM default.",
                         defaultTz.getID(), tzWhenMissing.getID());

        } finally {
            // Restore the original TZ environment variable (or remove it if it was absent).
            setEnv("TZ", originalTz);
        }
    }

    /**
     * Reflectively modifies the process environment map.
     *
     * @param key   the environment variable name
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable view.
        // Its underlying modifiable map is stored in a private field named "m".
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For the typical JDK implementation the class is java.util.Collections$UnmodifiableMap
        // which has a private field "m" holding the actual modifiable map.
        Field mField = envClass.getDeclaredField("m");
        mField.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);

        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }
    }
}
