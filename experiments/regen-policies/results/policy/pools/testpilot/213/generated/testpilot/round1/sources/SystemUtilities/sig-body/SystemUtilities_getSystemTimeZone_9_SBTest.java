package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 * The test manipulates the process environment map via reflection
 * to simulate the presence or absence of the TZ variable.
 */
public class SystemUtilities_getSystemTimeZone_9_SBTest {

    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve the original TZ value (may be null)
        String originalTz = System.getenv("TZ");

        // -----------------------------------------------------------------
        // 1) When TZ is set, the method must return the corresponding zone.
        // -----------------------------------------------------------------
        setEnv("TZ", "UTC");
        TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
        TimeZone expected = TimeZone.getTimeZone("UTC");
        assertEquals("When TZ=UTC the returned zone should be UTC", expected.getID(), tzFromMethod.getID());

        // -----------------------------------------------------------------
        // 2) When TZ is not set, the method must fall back to the default zone.
        // -----------------------------------------------------------------
        // Remove the variable
        setEnv("TZ", null);
        TimeZone tzFromMethod2 = SystemUtilities.getSystemTimeZone();
        TimeZone defaultTz = TimeZone.getDefault();
        assertEquals("When TZ is unset the returned zone should be the default", defaultTz.getID(), tzFromMethod2.getID());

        // -----------------------------------------------------------------
        // Restore original environment to avoid side‑effects for other tests.
        // -----------------------------------------------------------------
        setEnv("TZ", originalTz);
    }

    /**
     * Sets or removes an environment variable for the current JVM.
     * Works on both Windows and Unix‑like JDK implementations.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The environment map returned by System.getenv() is unmodifiable.
        // The following reflection hacks obtain the underlying mutable map.
        Map<String, String> env = System.getenv();

        // For most JDKs the map class is an unmodifiable wrapper.
        Class<?> envClass = env.getClass();

        // Try the "m" field (used by the unmodifiable map implementation)
        try {
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> mutable = (Map<String, String>) m.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
            return;
        } catch (NoSuchFieldException ignored) {
            // fall through to the ProcessEnvironment approach
        }

        // JDK internal class that holds the real environment map
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        // theEnvironment is the case‑sensitive map (Linux/macOS)
        try {
            Field theEnvironment = pe.getDeclaredField("theEnvironment");
            theEnvironment.setAccessible(true);
            Map<String, String> envMap = (Map<String, String>) theEnvironment.get(null);
            if (value == null) {
                envMap.remove(key);
            } else {
                envMap.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Windows uses a case‑insensitive map
        }

        // theCaseInsensitiveEnvironment is used on Windows
        try {
            Field ciEnv = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnv.setAccessible(true);
            Map<String, String> ciMap = (Map<String, String>) ciEnv.get(null);
            if (value == null) {
                ciMap.remove(key);
            } else {
                ciMap.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // If both attempts fail, we cannot modify the environment;
            // the test will still run but may not reflect the intended state.
        }
    }
}
