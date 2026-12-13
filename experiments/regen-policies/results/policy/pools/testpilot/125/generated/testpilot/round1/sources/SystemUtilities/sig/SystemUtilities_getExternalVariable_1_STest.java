package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_STest {

    /**
     * Helper that mutates the process environment map via reflection.
     * If {@code value} is {@code null} the variable is removed.
     */
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The actual class differs between JDK implementations.
        // Try to locate the underlying modifiable map.
        Class<?> envClass = env.getClass();

        // For the typical JDK implementation the field is named "m"
        // (java.util.Collections$UnmodifiableMap). If not found, fall back to
        // the ProcessEnvironment internal map.
        Field field = null;
        try {
            field = envClass.getDeclaredField("m");
        } catch (NoSuchFieldException ignored) {
            // JDK9+ uses a different internal class
            Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
            Field theCaseInsensitiveEnvironment = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironment.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
            // Also modify the normal environment map
            Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> envMap = (Map<String, String>) theEnvironmentField.get(null);
            if (value == null) {
                envMap.remove(key);
            } else {
                envMap.put(key, value);
            }
            return;
        }

        // Make the field accessible and get the underlying modifiable map
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> modifiableEnv = (Map<String, String>) field.get(env);
        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }

        // On some JDKs the map is wrapped again; clear the cache if present
        Field cacheField = Collections.class.getDeclaredField("unmodifiableMap");
        cacheField.setAccessible(true);
        cacheField.set(null, null);
    }

    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_VAR";

        // Preserve original state
        String originalProp = System.getProperty(varName);
        String originalEnv = System.getenv(varName);

        try {
            // Ensure a clean start
            System.clearProperty(varName);
            setEnv(varName, null);

            // 1. System property takes precedence
            System.setProperty(varName, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(varName));

            // 2. When property is absent, environment variable is used
            System.clearProperty(varName);
            setEnv(varName, "envValue");
            assertEquals("envValue", SystemUtilities.getExternalVariable(varName));

            // 3. When neither is present, result should be null
            setEnv(varName, null);
            assertNull(SystemUtilities.getExternalVariable(varName));
        } finally {
            // Restore original state
            if (originalProp != null) {
                System.setProperty(varName, originalProp);
            } else {
                System.clearProperty(varName);
            }
            if (originalEnv != null) {
                setEnv(varName, originalEnv);
            } else {
                setEnv(varName, null);
            }
        }
    }
}
