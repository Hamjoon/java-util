package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The single test method verifies the three possible lookup paths:
 * <ul>
 *   <li>value found in the environment</li>
 *   <li>value not in the environment but present as a system property</li>
 *   <li>value absent from both sources (returns {@code null})</li>
 * </ul>
 */
public class SystemUtilities_getExternalVariable_1_SDTest {

    /**
     * Helper that mutates the process environment map via reflection.
     * Works on typical Oracle/OpenJDK implementations for Java 8‑11.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the entry
     * @throws Exception if reflection fails
     */
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv() is an unmodifiable wrapper.
        // We obtain the underlying mutable map and edit it.
        Map<String, String> env = System.getenv();
        try {
            // For most JDKs the wrapper class is java.util.Collections$UnmodifiableMap
            Field m = env.getClass().getDeclaredField("m");
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> mutable = (Map<String, String>) m.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
        } catch (NoSuchFieldException e) {
            // On Windows the environment map is a ProcessEnvironment instance.
            // Fall back to the internal case‑insensitive map.
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        }
    }

    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_VAR_12345";

        // Ensure a clean start: no env var, no system property.
        setEnv(varName, null);
        System.clearProperty(varName);

        // -----------------------------------------------------------------
        // 1. Value present in the environment should be returned.
        // -----------------------------------------------------------------
        setEnv(varName, "envValue");
        assertEquals("envValue", SystemUtilities.getExternalVariable(varName));

        // -----------------------------------------------------------------
        // 2. If the environment variable is absent, the system property is used.
        // -----------------------------------------------------------------
        setEnv(varName, null);               // remove env entry
        System.setProperty(varName, "propValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(varName));

        // -----------------------------------------------------------------
        // 3. When neither source provides a value, the method returns null.
        // -----------------------------------------------------------------
        System.clearProperty(varName);
        assertNull(SystemUtilities.getExternalVariable(varName));

        // Clean up after ourselves (good practice for other tests).
        setEnv(varName, null);
    }
}
