package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilitiesTest {

    private static final String PROP_KEY = "com.cedarsoftware.util.testProp";
    private static final String ENV_KEY  = "COM_CEDARSOFTWARE_UTIL_TEST_ENV";

    private String originalPropValue;
    private Map<String, String> originalEnv;

    /**
     * Save the current state of the system property and the environment map before each test.
     */
    @Before
    public void setUp() throws Exception {
        originalPropValue = System.getProperty(PROP_KEY);
        originalEnv = getModifiableEnv();
    }

    /**
     * Restore the original state after each test to avoid side‑effects.
     */
    @After
    public void tearDown() throws Exception {
        // Restore system property
        if (originalPropValue != null) {
            System.setProperty(PROP_KEY, originalPropValue);
        } else {
            System.clearProperty(PROP_KEY);
        }

        // Restore environment variables
        setModifiableEnv(originalEnv);
    }

    @Test
    public void testReturnsSystemPropertyWhenSet() {
        System.setProperty(PROP_KEY, "propertyValue");
        // Ensure the environment does NOT contain the key
        removeEnvVar(ENV_KEY);

        String result = SystemUtilities.getExternalVariable(PROP_KEY);
        assertEquals("propertyValue", result);
    }

    @Test
    public void testSystemPropertyOverridesEnvVar() {
        System.setProperty(PROP_KEY, "propValue");
        setEnvVar(ENV_KEY, "envValue");

        String result = SystemUtilities.getExternalVariable(PROP_KEY);
        assertEquals("propValue", result);
    }

    @Test
    public void testFallsBackToEnvVarWhenPropertyIsEmpty() {
        System.setProperty(PROP_KEY, ""); // empty string should be treated as “not set”
        setEnvVar(ENV_KEY, "envOnlyValue");

        String result = SystemUtilities.getExternalVariable(PROP_KEY);
        assertEquals("envOnlyValue", result);
    }

    @Test
    public void testReturnsNullWhenBothAreMissing() {
        System.clearProperty(PROP_KEY);
        removeEnvVar(ENV_KEY);

        String result = SystemUtilities.getExternalVariable(PROP_KEY);
        assertNull(result);
    }

    @Test
    public void testReturnsNullWhenBothAreEmpty() {
        System.setProperty(PROP_KEY, "");
        setEnvVar(ENV_KEY, "");

        String result = SystemUtilities.getExternalVariable(PROP_KEY);
        assertNull(result);
    }

    @Test
    public void testNullKeyReturnsNull() {
        String result = SystemUtilities.getExternalVariable(null);
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /* Helper methods to manipulate environment variables via reflection.   */
    /* ---------------------------------------------------------------------- */

    /**
     * Returns a mutable copy of the current environment map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getModifiableEnv() throws Exception {
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvironmentField = pe.getDeclaredField("theEnvironment");
        theEnvironmentField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvironmentField.get(null);
        return new HashMap<>(env);
    }

    /**
     * Replaces the internal environment map with the supplied map.
     */
    @SuppressWarnings("unchecked")
    private void setModifiableEnv(Map<String, String> newEnv) throws Exception {
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvironmentField = pe.getDeclaredField("theEnvironment");
        theEnvironmentField.setAccessible(true);
        theEnvironmentField.set(null, newEnv);

        // Also replace the case‑insensitive map for Windows platforms
        try {
            Field ciEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            ciEnvField.set(null, newEnv);
        } catch (NoSuchFieldException ignored) {
            // Not on Windows – nothing to do
        }
    }

    /**
     * Inserts or updates a single environment variable.
     */
    private void setEnvVar(String key, String value) {
        try {
            Map<String, String> modifiable = getModifiableEnv();
            modifiable.put(key, value);
            setModifiableEnv(modifiable);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set env var '" + key + "'", e);
        }
    }

    /**
     * Removes a single environment variable if present.
     */
    private void removeEnvVar(String key) {
        try {
            Map<String, String> modifiable = getModifiableEnv();
            modifiable.remove(key);
            setModifiableEnv(modifiable);
        } catch (Exception e) {
            throw new RuntimeException("Unable to remove env var '" + key + "'", e);
        }
    }
}
