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
 */
public class SystemUtilities_getSystemTimeZone_8_SBTest {

    /**
     * Verifies that {@code SystemUtilities.getSystemTimeZone()} returns the TimeZone
     * indicated by the {@code TZ} environment variable when it is present, and falls back
     * to {@code TimeZone.getDefault()} when the variable is absent.
     */
    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original environment value (may be null)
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
     * Uses reflection to modify the internal, unmodifiable environment map.
     *
     * @param key   the environment variable name
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The actual map is stored in a private field called "m" inside the
        // Collections$UnmodifiableMap implementation.
        Class<?> unmodifiableMapClass = env.getClass();
        Field mField = null;
        // Different JDKs may have different concrete classes; walk the hierarchy.
        while (unmodifiableMapClass != null) {
            try {
                mField = unmodifiableMapClass.getDeclaredField("m");
                break;
            } catch (NoSuchFieldException ignored) {
                unmodifiableMapClass = unmodifiableMapClass.getSuperclass();
            }
        }
        if (mField == null) {
            // Fallback for JDK 9+ where the map is a ProcessEnvironment$VariableMap
            // which holds a field named "theCaseInsensitiveEnvironment".
            Class<?> processEnvClass = Class.forName("java.lang.ProcessEnvironment");
            Field theEnv = processEnvClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theEnv.setAccessible(true);
            Map<String, String> modifiableEnv = (Map<String, String>) theEnv.get(null);
            if (value == null) {
                modifiableEnv.remove(key);
            } else {
                modifiableEnv.put(key, value);
            }
            return;
        }

        mField.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);
        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }
    }
}
