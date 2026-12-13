package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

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
        // First try the JDK‑8 style unmodifiable map wrapper.
        try {
            Map<String, String> env = System.getenv();
            Class<?> envClass = env.getClass();
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> mutable = (Map<String, String>) m.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
            return;
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // JDK 9+ does not expose the "m" field – fall back to ProcessEnvironment.
        }

        // JDK 9+ – modify the internal maps inside java.lang.ProcessEnvironment.
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        // theEnvironment holds the mutable map.
        Field theEnvironment = pe.getDeclaredField("theEnvironment");
        theEnvironment.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvironment.get(null);
        if (value == null) {
            env.remove(key);
        } else {
            env.put(key, value);
        }

        // On Windows there is also a case‑insensitive map.
        try {
            Field ciEnv = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnv.setAccessible(true);
            Map<String, String> ci = (Map<String, String>) ciEnv.get(null);
            if (value == null) {
                ci.remove(key);
            } else {
                ci.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Not a Windows platform – nothing to do.
        }
    }
}
