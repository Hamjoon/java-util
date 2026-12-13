package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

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
     * Mutates the process environment map via reflection.
     * Works on Oracle/OpenJDK implementations for Java 8‑17 (module‑aware).
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the entry
     * @throws Exception if reflection fails
     */
    private static void setEnv(String key, String value) throws Exception {
        // The internal class that holds the mutable environment maps.
        // In Java 9+ the maps are stored in java.lang.ProcessEnvironment.
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // The map that backs the case‑sensitive environment (used on Unix).
        try {
            Field theEnvField = pe.getDeclaredField("theEnvironment");
            theEnvField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> env = (Map<String, String>) theEnvField.get(null);
            if (value == null) {
                env.remove(key);
            } else {
                env.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // On some JDK builds the field name is different; ignore and try the case‑insensitive map.
        }

        // The map that backs the case‑insensitive environment (used on Windows).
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
            // If both fields are missing we fall back to the older JDK 8 approach.
        }

        // Fallback for JDK 8 where the environment map is a Collections$UnmodifiableMap.
        // This block is only reached when the above reflection did not succeed.
        if (System.getenv().containsKey(key) == (value != null)) {
            // No need for a fallback – the environment has already been updated.
            return;
        }
        // JDK 8 path – modify the underlying mutable map inside the unmodifiable wrapper.
        Map<String, String> env = System.getenv();
        Field m = env.getClass().getDeclaredField("m");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> mutable = (Map<String, String>) m.get(env);
        if (value == null) {
            mutable.remove(key);
        } else {
            mutable.put(key, value);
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
