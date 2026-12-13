package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * The method should:
 * <ul>
 *   <li>Return the value of a matching system property if present.</li>
 *   <li>Otherwise return the value of a matching environment variable.</li>
 *   <li>Return {@code null} when neither is defined.</li>
 * </ul>
 */
public class SystemUtilities_getExternalVariable_1_SDUTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "SDU_TEST_VAR";

        // Preserve original state
        String originalProp = System.getProperty(key);
        String originalEnv = getEnv(key);

        try {
            // 1. Set both a system property and an environment variable.
            System.setProperty(key, "propValue");
            setEnv(key, "envValue");

            // Property should win over environment variable.
            assertEquals("propValue", SystemUtilities.getExternalVariable(key));

            // 2. Remove the system property – env var should be returned.
            System.clearProperty(key);
            assertEquals("envValue", SystemUtilities.getExternalVariable(key));

            // 3. Remove the environment variable – method should return null.
            setEnv(key, null);
            assertNull(SystemUtilities.getExternalVariable(key));
        } finally {
            // Restore original values to avoid side‑effects for other tests.
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
            setEnv(key, originalEnv);
        }
    }

    /**
     * Retrieves the value of an environment variable via reflection.
     */
    private static String getEnv(String name) throws Exception {
        Map<String, String> env = getModifiableEnvMap();
        return env.get(name);
    }

    /**
     * Sets or removes an environment variable via reflection.
     *
     * @param name  variable name
     * @param value value to set, or {@code null} to remove the entry
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String name, String value) throws Exception {
        Map<String, String> env = getModifiableEnvMap();
        if (value == null) {
            env.remove(name);
        } else {
            env.put(name, value);
        }
    }

    /**
     * Obtains a mutable view of the process environment map.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnvMap() throws Exception {
        // For Java 9+ the environment map is stored in the unmodifiable map returned by System.getenv()
        // We replace its underlying modifiable map via reflection.
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        Field theUnmodifiableMapField;
        Map<String, String> env = System.getenv();

        // Try the JDK 8/11 field name first
        try {
            theUnmodifiableMapField = processEnvironmentClass.getDeclaredField("theUnmodifiableEnvironment");
        } catch (NoSuchFieldException e) {
            // JDK 9+ uses a different field name
            theUnmodifiableMapField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
        }
        theUnmodifiableMapField.setAccessible(true);
        Object unmodifiableMap = theUnmodifiableMapField.get(null);

        // The unmodifiable map is an instance of java.util.Collections$UnmodifiableMap.
        // Its underlying mutable map is stored in the private field "m".
        Field m = unmodifiableMap.getClass().getDeclaredField("m");
        m.setAccessible(true);
        return (Map<String, String>) m.get(unmodifiableMap);
    }
}
