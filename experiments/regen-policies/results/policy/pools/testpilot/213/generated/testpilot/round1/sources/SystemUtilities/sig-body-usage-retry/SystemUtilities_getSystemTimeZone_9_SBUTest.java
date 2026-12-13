package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class SystemUtilities_getSystemTimeZone_9_SBUTest {

    /**
     * Helper that returns a mutable view of the process environment.
     * Works on both Windows and non‑Windows JDK implementations.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnvironment() throws Exception {
        // The implementation class that holds the real environment map.
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // For the normal (case‑sensitive) map.
        Field theEnvField = pe.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvField.get(null);
        if (env != null) {
            return env;
        }

        // Fallback for JDKs that expose the map via an unmodifiable wrapper.
        // This mirrors the logic used in many open‑source projects.
        Field theUnmodifiableEnvField = pe.getDeclaredField("theUnmodifiableEnvironment");
        theUnmodifiableEnvField.setAccessible(true);
        Map<String, String> unmodifiable = (Map<String, String>) theUnmodifiableEnvField.get(null);
        // The underlying map is stored in the private field "m" of the wrapper.
        Field mField = Collections.unmodifiableMap(unmodifiable).getClass().getDeclaredField("m");
        mField.setAccessible(true);
        return (Map<String, String>) mField.get(unmodifiable);
    }

    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve original state
        Map<String, String> env = getModifiableEnvironment();
        String originalTz = env.get("TZ");

        try {
            // ---- Scenario 1: TZ environment variable is set ----
            env.put("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should never be null", tzFromEnv);
            assertEquals("When TZ=UTC the returned TimeZone ID should be UTC",
                    TimeZone.getTimeZone("UTC").getID(),
                    tzFromEnv.getID());

            // ---- Scenario 2: TZ environment variable is removed ----
            env.remove("TZ");
            TimeZone tzDefault = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should never be null", tzDefault);
            assertEquals("When TZ is not set the method should return the default TimeZone",
                    TimeZone.getDefault().getID(),
                    tzDefault.getID());

        } finally {
            // Restore original environment
            if (originalTz != null) {
                env.put("TZ", originalTz);
            } else {
                env.remove("TZ");
            }
        }
    }
}
