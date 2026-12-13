package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBTest {

    /**
     * Verifies that the method returns a system property when present,
     * falls back to an environment variable when the property is missing or empty,
     * and returns {@code null} when neither is defined.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_VAR_JUNIT_12345";

        // Preserve any existing state so the test does not pollute the JVM.
        String originalProp = System.getProperty(varName);
        String originalEnv = System.getenv(varName);

        try {
            // -----------------------------------------------------------------
            // 1. System property present – should be returned even if env var exists.
            // -----------------------------------------------------------------
            System.setProperty(varName, "propValue");
            setEnv(varName, "envValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(varName));

            // -----------------------------------------------------------------
            // 2. System property cleared – should fall back to env var.
            // -----------------------------------------------------------------
            System.clearProperty(varName);
            assertEquals("envValue", SystemUtilities.getExternalVariable(varName));

            // -----------------------------------------------------------------
            // 3. System property present but empty – should fall back to env var.
            // -----------------------------------------------------------------
            System.setProperty(varName, "");
            setEnv(varName, "envValue2");
            assertEquals("envValue2", SystemUtilities.getExternalVariable(varName));

            // -----------------------------------------------------------------
            // 4. Neither property nor env var present – should return null.
            // -----------------------------------------------------------------
            System.clearProperty(varName);
            setEnv(varName, null);
            assertNull(SystemUtilities.getExternalVariable(varName));
        } finally {
            // Restore original state.
            if (originalProp != null) {
                System.setProperty(varName, originalProp);
            } else {
                System.clearProperty(varName);
            }
            setEnv(varName, originalEnv);
        }
    }

    /**
     * Mutates the process environment map via reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the entry
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable wrapper.
        // Its underlying mutable map is stored in a private field named "m".
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For most JDK implementations the class is java.util.Collections$UnmodifiableMap
        Field field = envClass.getDeclaredField("m");
        field.setAccessible(true);
        Map<String, String> mutableEnv = (Map<String, String>) field.get(env);

        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
    }
}
