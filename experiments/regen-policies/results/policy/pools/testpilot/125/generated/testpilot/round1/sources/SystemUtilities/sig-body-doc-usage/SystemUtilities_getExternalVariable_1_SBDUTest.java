package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBDUTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_VAR_JUNIT";

        // Preserve original state
        String originalProp = System.getProperty(key);
        String originalEnv = System.getenv(key);

        try {
            // 1. Environment variable present, system property also present → property wins
            setEnv(key, "envValue");
            System.setProperty(key, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(key));

            // 2. System property cleared → env var is returned
            System.clearProperty(key);
            assertEquals("envValue", SystemUtilities.getExternalVariable(key));

            // 3. Neither property nor env var set → null returned
            setEnv(key, null);
            assertNull(SystemUtilities.getExternalVariable(key));

            // 4. Empty variable name → null returned
            assertNull(SystemUtilities.getExternalVariable(""));
        } finally {
            // Restore original system property
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
            // Restore original environment variable
            setEnv(key, originalEnv);
        }
    }

    /**
     * Mutates the process environment map via reflection.
     * Works on most Oracle/OpenJDK implementations.
     *
     * @param key   environment variable name
     * @param value value to set; if null the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv()
        Map<String, String> env = System.getenv();

        try {
            // For the typical case where the map is a java.util.Collections$UnmodifiableMap
            Class<?> envClass = env.getClass();
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> mutableEnv = (Map<String, String>) m.get(env);
            if (value == null) {
                mutableEnv.remove(key);
            } else {
                mutableEnv.put(key, value);
            }
        } catch (NoSuchFieldException e) {
            // For Windows where the map is a ProcessEnvironment instance
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
            Field theUnmodifiableEnvironment = pe.getDeclaredField("theUnmodifiableEnvironment");
            theUnmodifiableEnvironment.setAccessible(true);
            Map<String, String> unmodifiable = (Map<String, String>) theUnmodifiableEnvironment.get(null);
            Field m = unmodifiable.getClass().getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> mutableEnv = (Map<String, String>) m.get(unmodifiable);
            if (value == null) {
                mutableEnv.remove(key);
            } else {
                mutableEnv.put(key, value);
            }

            // Also handle case‑insensitive map on Windows
            try {
                Field theCaseInsensitiveEnvironment = pe.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironment.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            } catch (NoSuchFieldException ignored) {
                // Not present on non‑Windows platforms – ignore
            }
        }
    }
}
