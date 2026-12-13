package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Collections;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The single test method verifies:
 * <ul>
 *   <li>System property takes precedence over environment variable.</li>
 *   <li>When the system property is absent, the environment variable is returned.</li>
 *   <li>When neither is present, {@code null} is returned.</li>
 *   <li>An empty or {@code null} variable name also yields {@code null}.</li>
 * </ul>
 */
public class SystemUtilities_getExternalVariable_1_SBUTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String varName = "TEST_VAR_12345";

        // -----------------------------------------------------------------
        // 1. System property takes precedence over environment variable
        // -----------------------------------------------------------------
        System.setProperty(varName, "propValue");
        // (temporarily add an env var to ensure the fallback would be different)
        setEnv(varName, "envValue");
        try {
            String result = SystemUtilities.getExternalVariable(varName);
            assertEquals("System property should win over env var", "propValue", result);
        } finally {
            System.clearProperty(varName);
            removeEnv(varName);
        }

        // -----------------------------------------------------------------
        // 2. Fallback to environment variable when system property missing
        // -----------------------------------------------------------------
        setEnv(varName, "envOnly");
        try {
            String result = SystemUtilities.getExternalVariable(varName);
            assertEquals("Should return the environment variable when no system property",
                         "envOnly", result);
        } finally {
            removeEnv(varName);
        }

        // -----------------------------------------------------------------
        // 3. Return null when neither property nor env var is present
        // -----------------------------------------------------------------
        String result = SystemUtilities.getExternalVariable(varName);
        assertNull("When variable is absent everywhere, result must be null", result);

        // -----------------------------------------------------------------
        // 4. Empty or null variable name returns null
        // -----------------------------------------------------------------
        assertNull("Empty variable name should return null", SystemUtilities.getExternalVariable(""));
        assertNull("Null variable name should return null", SystemUtilities.getExternalVariable(null));
    }

    /**
     * Inserts a key/value pair into the process environment map using reflection.
     * Works on both Windows and Unix based JDK implementations.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();
        // The actual modifiable map is stored in a private field called "m"
        Class<?> envClass = env.getClass();

        // For the typical JDK implementation the class is java.util.Collections$UnmodifiableMap
        Field mField = null;
        while (envClass != null) {
            try {
                mField = envClass.getDeclaredField("m");
                break;
            } catch (NoSuchFieldException ignored) {
                envClass = envClass.getSuperclass();
            }
        }
        if (mField == null) {
            throw new IllegalStateException("Unable to locate the modifiable environment map");
        }
        mField.setAccessible(true);
        Object obj = mField.get(env);
        Map<String, String> modifiable = (Map<String, String>) obj;
        modifiable.put(key, value);
    }

    /**
     * Removes a key from the process environment map using reflection.
     */
    @SuppressWarnings("unchecked")
    private static void removeEnv(String key) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        Field mField = null;
        while (envClass != null) {
            try {
                mField = envClass.getDeclaredField("m");
                break;
            } catch (NoSuchFieldException ignored) {
                envClass = envClass.getSuperclass();
            }
        }
        if (mField == null) {
            throw new IllegalStateException("Unable to locate the modifiable environment map");
        }
        mField.setAccessible(true);
        Object obj = mField.get(env);
        Map<String, String> modifiable = (Map<String, String>) obj;
        modifiable.remove(key);
    }
}
