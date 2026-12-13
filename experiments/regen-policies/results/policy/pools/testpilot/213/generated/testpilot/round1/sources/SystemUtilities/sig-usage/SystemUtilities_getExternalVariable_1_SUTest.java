package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * The method is expected to first look for a system property with the given name.
 * If the property is not present, it should fall back to the environment variable.
 */
public class SystemUtilities_getExternalVariable_1_SUTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_VAR";

        // -----------------------------------------------------------------
        // 1. Verify that a system property takes precedence over an env var.
        // -----------------------------------------------------------------
        System.setProperty(key, "propValue");

        // (Optionally) ensure an environment variable with the same name exists
        // so we can be sure the property wins.
        setEnv(key, "envValue");

        String result = SystemUtilities.getExternalVariable(key);
        assertEquals("The system property should be returned when present", "propValue", result);

        // Clean up the property for the next part of the test.
        System.clearProperty(key);
        removeEnv(key);

        // -----------------------------------------------------------------
        // 2. Verify that when no system property exists, the env var is used.
        // -----------------------------------------------------------------
        setEnv(key, "envOnlyValue");

        result = SystemUtilities.getExternalVariable(key);
        assertEquals("The environment variable should be returned when no system property exists",
                "envOnlyValue", result);

        // -----------------------------------------------------------------
        // 3. Verify that a missing key returns null.
        // -----------------------------------------------------------------
        removeEnv(key);
        result = SystemUtilities.getExternalVariable(key);
        assertNull("When neither a system property nor an environment variable exists, null should be returned", result);
    }

    /**
     * Inserts or replaces an entry in the process environment map.
     *
     * @param key   the environment variable name
     * @param value the value to associate with the name
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Obtain the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The actual implementation class is a private inner class of java.util.Collections
        // named UnmodifiableMap. It holds a reference to the mutable map in a field called "m".
        Class<?> unmodifiableMapClass = env.getClass();
        Field m = unmodifiableMapClass.getDeclaredField("m");
        m.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) m.get(env);
        modifiableEnv.put(key, value);
    }

    /**
     * Removes an entry from the process environment map.
     *
     * @param key the environment variable name to remove
     */
    @SuppressWarnings("unchecked")
    private static void removeEnv(String key) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> unmodifiableMapClass = env.getClass();
        Field m = unmodifiableMapClass.getDeclaredField("m");
        m.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) m.get(env);
        modifiableEnv.remove(key);
    }
}
