package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBDTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_VAR_12345";

        // Ensure a clean slate
        System.clearProperty(varName);
        removeEnv(varName);

        // 1. Null or empty key returns null
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));

        // 2. System property takes precedence over environment variable
        System.setProperty(varName, "propValue");
        setEnv(varName, "envValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(varName));

        // 3. When property is absent, environment variable is used
        System.clearProperty(varName);
        assertEquals("envValue", SystemUtilities.getExternalVariable(varName));

        // 4. When both are absent, result is null
        removeEnv(varName);
        assertNull(SystemUtilities.getExternalVariable(varName));

        // Clean up
        System.clearProperty(varName);
        removeEnv(varName);
    }

    /**
     * Inserts or updates an environment variable for the current process.
     */
    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = System.getenv();
        try {
            // For the typical JDK implementation (java.util.Collections$UnmodifiableMap)
            Class<?> unmodifiableMapClass = Class.forName("java.util.Collections$UnmodifiableMap");
            if (unmodifiableMapClass.isInstance(env)) {
                Field mField = unmodifiableMapClass.getDeclaredField("m");
                mField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);
                modifiableEnv.put(key, value);
                return;
            }
        } catch (ClassNotFoundException ignored) {
            // fall through to other approach
        }

        // For other JDKs (e.g., ProcessEnvironment)
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        try {
            Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> envMap = (Map<String, String>) theEnvironmentField.get(null);
            envMap.put(key, value);
        } catch (NoSuchFieldException ignored) {
            // ignore – not all JDKs expose this field
        }

        try {
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnvMap = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            ciEnvMap.put(key, value);
        } catch (NoSuchFieldException ignored) {
            // ignore – not all platforms have this map
        }
    }

    /**
     * Removes an environment variable for the current process.
     */
    private static void removeEnv(String key) throws Exception {
        Map<String, String> env = System.getenv();
        try {
            Class<?> unmodifiableMapClass = Class.forName("java.util.Collections$UnmodifiableMap");
            if (unmodifiableMapClass.isInstance(env)) {
                Field mField = unmodifiableMapClass.getDeclaredField("m");
                mField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);
                modifiableEnv.remove(key);
                return;
            }
        } catch (ClassNotFoundException ignored) {
            // fall through
        }

        // For other JDKs
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        try {
            Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> envMap = (Map<String, String>) theEnvironmentField.get(null);
            envMap.remove(key);
        } catch (NoSuchFieldException ignored) {
            // ignore
        }

        try {
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnvMap = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            ciEnvMap.remove(key);
        } catch (NoSuchFieldException ignored) {
            // ignore
        }
    }
}
