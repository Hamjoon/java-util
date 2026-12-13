package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBDTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_VAR_123";

        // Clean any previous state
        System.clearProperty(key);
        setEnv(key, null);

        // 1) System property is present – it should win over the environment variable
        System.setProperty(key, "propValue");
        setEnv(key, "envValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(key));

        // 2) System property cleared – the environment variable should be returned
        System.clearProperty(key);
        assertEquals("envValue", SystemUtilities.getExternalVariable(key));

        // 3) Neither property nor environment variable – should return null
        setEnv(key, null);
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    /**
     * Sets or removes an environment variable for the current JVM using reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the environment map (it is unmodifiable on most JDKs)
        Map<String, String> env = System.getenv();

        // The underlying map is stored in a private field; its name differs between JDK implementations.
        Field field;
        try {
            // Most Linux/Unix JDKs
            field = env.getClass().getDeclaredField("m");
        } catch (NoSuchFieldException e) {
            // Windows JDKs use a case‑insensitive map
            field = env.getClass().getDeclaredField("theCaseInsensitiveEnvironment");
        }
        field.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) field.get(env);

        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }

        // Also clear the cached unmodifiable map if present (JDK 9+)
        try {
            Class<?> processEnvironment = Class.forName("java.lang.ProcessEnvironment");
            Field theUnmodifiable = processEnvironment.getDeclaredField("theUnmodifiableEnvironment");
            theUnmodifiable.setAccessible(true);
            Map<String, String> unmodifiable = (Map<String, String>) theUnmodifiable.get(null);
            // The unmodifiable map wraps the same underlying map, so no further action needed.
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // Not all JDKs expose this field; it's safe to ignore.
        }
    }
}
