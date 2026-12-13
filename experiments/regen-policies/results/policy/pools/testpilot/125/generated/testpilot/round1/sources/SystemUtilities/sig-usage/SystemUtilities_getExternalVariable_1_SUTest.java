package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SUTest {

    /**
     * Tests that {@link SystemUtilities#getExternalVariable(String)} first checks a system property,
     * then falls back to an environment variable, and finally returns {@code null} when neither is set.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_EXTERNAL_VAR";

        // 1. System property takes precedence
        System.setProperty(varName, "propValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(varName));
        System.clearProperty(varName);

        // 2. When no system property, environment variable is used
        setEnv(varName, "envValue");
        assertEquals("envValue", SystemUtilities.getExternalVariable(varName));

        // 3. When neither property nor env var exists, result is null
        setEnv(varName, null);
        assertNull(SystemUtilities.getExternalVariable(varName));
    }

    /**
     * Mutates the process environment map via reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The environment map returned by System.getenv() is an unmodifiable wrapper.
        // We need to reach the underlying mutable map.
        Map<String, String> env = System.getenv();

        // For the typical JDK implementation the wrapper class is Collections$UnmodifiableMap
        Class<?> envClass = env.getClass();
        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            // Unwrap the map
            Field mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Object innerMap = mField.get(env);

            // The inner map may itself be a wrapper; get its 'm' field if present
            Class<?> innerClass = innerMap.getClass();
            Field innerMField;
            try {
                innerMField = innerClass.getDeclaredField("m");
                innerMField.setAccessible(true);
                Map<String, String> modifiable = (Map<String, String>) innerMField.get(innerMap);
                if (value == null) {
                    modifiable.remove(key);
                } else {
                    modifiable.put(key, value);
                }
            } catch (NoSuchFieldException ignored) {
                // If there is no further wrapper, treat innerMap as mutable
                Map<String, String> modifiable = (Map<String, String>) innerMap;
                if (value == null) {
                    modifiable.remove(key);
                } else {
                    modifiable.put(key, value);
                }
            }
        } else {
            // Fallback for other JDK implementations (e.g., ProcessEnvironment)
            try {
                Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
                Field theEnvironment = pe.getDeclaredField("theEnvironment");
                theEnvironment.setAccessible(true);
                Map<String, String> envMap = (Map<String, String>) theEnvironment.get(null);
                if (value == null) {
                    envMap.remove(key);
                } else {
                    envMap.put(key, value);
                }

                // On Windows there is also a case‑insensitive map
                Field theCaseInsensitiveEnvironment = pe.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironment.setAccessible(true);
                Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
                if (value == null) {
                    cienv.remove(key);
                } else {
                    cienv.put(key, value);
                }
            } catch (ClassNotFoundException | NoSuchFieldException ignored) {
                // As a last resort, try to modify the map returned by Collections.unmodifiableMap
                Field f = Collections.class.getDeclaredField("EMPTY_MAP");
                f.setAccessible(true);
                // No‑op – this path is unlikely to be needed in modern JDKs.
            }
        }
    }
}
