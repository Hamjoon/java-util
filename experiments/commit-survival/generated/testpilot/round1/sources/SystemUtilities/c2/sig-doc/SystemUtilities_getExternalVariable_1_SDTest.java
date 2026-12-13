package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SDTest {

    /**
     * Verifies that {@code getExternalVariable} returns the value from an environment variable
     * when present, falls back to a system property when the environment variable is absent,
     * and returns {@code null} when neither is defined.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_EXTERNAL_VAR";

        // --- 1. Environment variable present, system property also present ---
        setEnv(varName, "envValue");
        System.setProperty(varName, "propValue");

        String result = SystemUtilities.getExternalVariable(varName);
        assertThat("Should return the environment variable value when it exists", result,
                Matchers.is("envValue"));

        // --- 2. Environment variable removed, system property remains ---
        setEnv(varName, null); // remove env var
        result = SystemUtilities.getExternalVariable(varName);
        assertThat("Should fall back to the system property when env var is missing", result,
                Matchers.is("propValue"));

        // --- 3. Both environment variable and system property removed ---
        System.clearProperty(varName);
        result = SystemUtilities.getExternalVariable(varName);
        assertThat("Should return null when neither env var nor system property is set", result,
                Matchers.nullValue());

        // Clean‑up: ensure no residue for other tests
        setEnv(varName, null);
        System.clearProperty(varName);
    }

    /**
     * Sets or removes an environment variable for the current JVM using reflection.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The underlying map is stored in a private static field inside the
        // ProcessEnvironment class (for Oracle/OpenJDK) or in the case‑insensitive map
        // for Windows. We handle both possibilities.
        Class<?> envClass = env.getClass();

        // For the typical case where the map is an instance of java.util.Collections$UnmodifiableMap
        Field mField = null;
        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            // The field "m" holds the modifiable map
            mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Object modifiableMap = mField.get(env);
            Map<String, String> map = (Map<String, String>) modifiableMap;
            if (value == null) {
                map.remove(key);
            } else {
                map.put(key, value);
            }
        } else {
            // Fallback for other JVM implementations (e.g., Android)
            // Attempt to locate the internal map via the ProcessEnvironment class
            Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");
            try {
                Field theEnvironmentField = peClass.getDeclaredField("theEnvironment");
                theEnvironmentField.setAccessible(true);
                Map<String, String> theEnvironment = (Map<String, String>) theEnvironmentField.get(null);
                if (value == null) {
                    theEnvironment.remove(key);
                } else {
                    theEnvironment.put(key, value);
                }
                // Also handle the case‑insensitive map used on Windows
                Field theCaseInsensitiveEnvironmentField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironmentField.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            } catch (NoSuchFieldException nsfe) {
                // As a last resort, replace the whole environment map (works on some JVMs)
                Field envField = envClass.getDeclaredField("env");
                envField.setAccessible(true);
                Map<String, String> map = (Map<String, String>) envField.get(env);
                if (value == null) {
                    map.remove(key);
                } else {
                    map.put(key, value);
                }
            }
        }
    }
}
