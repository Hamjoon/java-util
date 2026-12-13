package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Collections;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The test verifies that an environment variable is preferred over a system property,
 * and that the system property is used as a fallback when the environment variable is absent.
 */
public class SystemUtilities_getExternalVariable_1_SDUTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_EXTERNAL_VAR_12345";

        // Preserve any existing values so we can restore them after the test
        String originalEnv = System.getenv(key);
        String originalProp = System.getProperty(key);

        try {
            // ---- Scenario 1: only system property is set -----------------
            // Ensure the environment variable is NOT present
            setEnv(key, null);
            System.setProperty(key, "propertyValue");

            String result = SystemUtilities.getExternalVariable(key);
            assertEquals("When env var is missing, the system property should be returned",
                         "propertyValue", result);

            // ---- Scenario 2: both env var and system property are set -------
            setEnv(key, "envValue");
            // keep the same system property ("propertyValue")

            result = SystemUtilities.getExternalVariable(key);
            assertEquals("Environment variable should take precedence over system property",
                         "envValue", result);

            // ---- Scenario 3: neither env var nor system property set ----------
            setEnv(key, null);
            System.clearProperty(key);

            result = SystemUtilities.getExternalVariable(key);
            assertNull("When neither env var nor system property is set, result should be null", result);
        } finally {
            // Restore original state
            setEnv(key, originalEnv);
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
        }
    }

    /**
     * Sets or removes an environment variable for the current JVM using reflection.
     * Works on Oracle/OpenJDK implementations where the environment map is a
     * {@code java.util.Collections$UnmodifiableMap} wrapping a mutable map.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The actual mutable map is stored in a private field named "m" inside the
        // UnmodifiableMap implementation.
        Class<?> unmodifiableMapClass = env.getClass();
        Field mField = null;

        // Different JDKs may have different internal classes; try to locate the field.
        while (unmodifiableMapClass != null) {
            try {
                mField = unmodifiableMapClass.getDeclaredField("m");
                break;
            } catch (NoSuchFieldException e) {
                unmodifiableMapClass = unmodifiableMapClass.getSuperclass();
            }
        }

        if (mField == null) {
            // Fallback for JDK 9+ where the map is a ProcessEnvironment$VariableMap
            // which contains a field named "theCaseInsensitiveEnvironment" in Windows.
            // For simplicity, we attempt to modify the internal map via the
            // ProcessEnvironment class directly.
            Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");
            Field theEnvironmentField = peClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            Map<String, String> modifiableEnv = (Map<String, String>) theEnvironmentField.get(null);
            if (value == null) {
                modifiableEnv.remove(key);
            } else {
                modifiableEnv.put(key, value);
            }

            // Also handle the case‑insensitive map on Windows
            try {
                Field ciEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
                ciEnvField.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            } catch (NoSuchFieldException ignored) {
            }
            return;
        }

        // Make the field accessible and modify the underlying map
        mField.setAccessible(true);
        Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);
        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }

        // Some JDKs also keep a separate map for case‑insensitive look‑ups (Windows)
        try {
            Field caseInsensitiveField = env.getClass().getDeclaredField("caseInsensitiveEnvironment");
            caseInsensitiveField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) caseInsensitiveField.get(env);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
        }
    }
}
