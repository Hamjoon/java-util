package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * All assertions are performed inside a single @Test method as required.
 */
public class SystemUtilities_getExternalVariable_1_SBTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify null / empty input returns null
        // -----------------------------------------------------------------
        assertNull("null argument should return null", SystemUtilities.getExternalVariable(null));
        assertNull("empty string argument should return null", SystemUtilities.getExternalVariable(""));

        // -----------------------------------------------------------------
        // 2. Prepare a unique variable name for the test
        // -----------------------------------------------------------------
        final String VAR_NAME = "SBTEST_EXTERNAL_VAR";

        // Ensure no stray system property interferes
        System.clearProperty(VAR_NAME);

        // -----------------------------------------------------------------
        // 3. Inject an environment variable via reflection (works on Oracle/OpenJDK)
        // -----------------------------------------------------------------
        setEnv(VAR_NAME, "envValue");

        // At this point only the environment variable is present
        assertEquals("Should read value from environment when no system property",
                "envValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 4. Add a system property – it must take precedence over the env var
        // -----------------------------------------------------------------
        System.setProperty(VAR_NAME, "propValue");
        assertEquals("System property should override environment variable",
                "propValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 5. Remove the property value (set to empty) – fallback to env var again
        // -----------------------------------------------------------------
        System.setProperty(VAR_NAME, "");
        assertEquals("Empty system property should cause fallback to environment variable",
                "envValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 6. Clean‑up
        // -----------------------------------------------------------------
        System.clearProperty(VAR_NAME);
        // Remove the injected env entry to avoid side‑effects for other tests
        setEnv(VAR_NAME, null);
    }

    /**
     * Inserts or removes an entry from the process environment map using reflection.
     * Works for the typical Oracle/OpenJDK implementations on both Windows and Unix.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the entry
     * @throws Exception if reflection fails
     */
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is unmodifiable; we need to reach the
        // underlying mutable map that the JDK uses internally.
        Map<String, String> env = System.getenv();

        // Try the "m" field used by the unmodifiable map wrapper (most JDKs)
        try {
            Class<?> envClass = env.getClass();
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> mutable = (Map<String, String>) m.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
            return;
        } catch (NoSuchFieldException ignored) {
            // Fall back to ProcessEnvironment internal maps
        }

        // For Java 9+ the internal class is java.lang.ProcessEnvironment
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        // The case‑insensitive map used on Windows
        try {
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Not a Windows JVM – ignore
        }

        // The regular environment map
        Field envField = pe.getDeclaredField("theUnmodifiableEnvironment");
        envField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> unmodifiableEnv = (Map<String, String>) envField.get(null);
        // The unmodifiable map wraps a mutable map stored in a private field "m"
        Field m = unmodifiableEnv.getClass().getDeclaredField("m");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> mutable = (Map<String, String>) m.get(unmodifiableEnv);
        if (value == null) {
            mutable.remove(key);
        } else {
            mutable.put(key, value);
        }
    }
}
