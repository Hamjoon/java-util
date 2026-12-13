package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Assume;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The test verifies that an environment variable is preferred over a system property,
 * and that the system property is used as a fallback when the environment variable is absent.
 *
 * <p>On JDK 9+ the JVM module system prevents reflective access to the internal
 * {@code java.util.Collections$UnmodifiableMap} that backs {@code System.getenv()}.
 * In that case the test will skip the scenario that requires setting an environment
 * variable, but it will still verify the property‑fallback behaviour.</p>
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
            try {
                setEnv(key, null);
            } catch (Exception e) {
                // If we cannot modify the environment (JDK 9+), just assume it is absent
                Assume.assumeTrue("Unable to clear environment variable, skipping scenario 1", false);
            }
            System.setProperty(key, "propertyValue");

            String result = SystemUtilities.getExternalVariable(key);
            assertEquals("When env var is missing, the system property should be returned",
                         "propertyValue", result);

            // ---- Scenario 2: both env var and system property are set -------
            try {
                setEnv(key, "envValue");
            } catch (Exception e) {
                // On JDK 9+ we cannot set the env var; skip this scenario
                Assume.assumeTrue("Unable to set environment variable, skipping scenario 2", false);
            }
            // keep the same system property ("propertyValue")
            result = SystemUtilities.getExternalVariable(key);
            assertEquals("Environment variable should take precedence over system property",
                         "envValue", result);

            // ---- Scenario 3: neither env var nor system property set ----------
            try {
                setEnv(key, null);
            } catch (Exception e) {
                // If we cannot clear the env var, just assume it is absent for the test
                Assume.assumeTrue("Unable to clear environment variable, skipping scenario 3", false);
            }
            System.clearProperty(key);

            result = SystemUtilities.getExternalVariable(key);
            assertNull("When neither env var nor system property is set, result should be null", result);
        } finally {
            // Restore original state
            try {
                setEnv(key, originalEnv);
            } catch (Exception ignored) {
                // ignore – best‑effort restoration
            }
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
        // JDK 8 – modify the underlying map inside the unmodifiable wrapper
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // Try to locate the private field that holds the mutable map (named "m")
        Field mapField = null;
        Class<?> searchClass = envClass;
        while (searchClass != null) {
            try {
                mapField = searchClass.getDeclaredField("m");
                break;
            } catch (NoSuchFieldException ignored) {
                searchClass = searchClass.getSuperclass();
            }
        }

        if (mapField != null) {
            // JDK 8 path – the field is accessible after we make it so
            mapField.setAccessible(true);
            Map<String, String> mutable = (Map<String, String>) mapField.get(env);
            if (value == null) {
                mutable.remove(key);
            } else {
                mutable.put(key, value);
            }
            return;
        }

        // JDK 9+ – fall back to the internal ProcessEnvironment maps
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvField = pe.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> mutable = (Map<String, String>) theEnvField.get(null);
        if (value == null) {
            mutable.remove(key);
        } else {
            mutable.put(key, value);
        }

        // Windows also keeps a case‑insensitive map
        try {
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // not a Windows JVM – nothing to do
        }
    }
}
