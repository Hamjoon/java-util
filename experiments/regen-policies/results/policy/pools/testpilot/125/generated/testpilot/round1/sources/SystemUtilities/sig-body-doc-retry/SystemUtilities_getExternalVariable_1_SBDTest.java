package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * The test manipulates the process environment via reflection on the
 * {@code java.util.Collections$UnmodifiableMap} that backs {@code System.getenv()}.
 * This works on Java 9+ without requiring {@code --add-opens} because the
 * underlying mutable map is a regular {@link HashMap} that can be accessed
 * reflectively.
 */
public class SystemUtilities_getExternalVariable_1_SBDTest {

    /**
     * Verifies the lookup order (system property → environment variable) and the handling of
     * null/empty keys. The test mutates the process environment for the duration of the
     * test and restores the original state afterwards.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "SBDTEST_VAR_42";

        // Preserve original state
        String originalProp = System.getProperty(key);
        Map<String, String> originalEnv = new HashMap<>(getModifiableEnv());

        // Ensure a clean start
        System.clearProperty(key);
        removeEnv(key);

        try {
            // 1. Neither property nor env var set → null
            assertNull(SystemUtilities.getExternalVariable(key));

            // 2. System property set → returns property value
            System.setProperty(key, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(key));

            // 3. Property cleared, env var set → returns env value
            System.clearProperty(key);
            setEnv(key, "envValue");
            assertEquals("envValue", SystemUtilities.getExternalVariable(key));

            // 4. Both set → property wins
            System.setProperty(key, "propValue2");
            setEnv(key, "envValue2");
            assertEquals("propValue2", SystemUtilities.getExternalVariable(key));

            // 5. Null or empty key → null
            assertNull(SystemUtilities.getExternalVariable(null));
            assertNull(SystemUtilities.getExternalVariable(""));
            assertNull(SystemUtilities.getExternalVariable("   "));
        } finally {
            // Restore original state
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
            setEnvMap(originalEnv);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods to manipulate the environment map via reflection.    */
    /* --------------------------------------------------------------------- */

    /**
     * Returns the mutable map that backs {@code System.getenv()}.
     *
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnv() throws Exception {
        Map<String, String> env = System.getenv();
        // In the JDK the map is an instance of Collections$UnmodifiableMap.
        // That class holds the real mutable map in a private field called "m".
        Class<?> envClass = env.getClass();
        if ("java.util.Collections$UnmodifiableMap".equals(envClass.getName())) {
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            return (Map<String, String>) m.get(env);
        }
        // Fallback – some JDKs may return a mutable map directly.
        return env;
    }

    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = getModifiableEnv();
        env.put(key, value);
    }

    private static void removeEnv(String key) throws Exception {
        Map<String, String> env = getModifiableEnv();
        env.remove(key);
    }

    /**
     * Replaces the current environment map with the supplied one.
     *
     * @param newEnv the map that should become the current environment
     * @throws Exception if reflection fails
     */
    private static void setEnvMap(Map<String, String> newEnv) throws Exception {
        Map<String, String> env = getModifiableEnv();
        env.clear();
        env.putAll(newEnv);
    }
}
