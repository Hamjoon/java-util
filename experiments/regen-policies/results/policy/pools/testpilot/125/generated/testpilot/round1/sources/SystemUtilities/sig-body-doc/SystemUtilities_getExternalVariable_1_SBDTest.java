package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBDTest {

    /**
     * Verifies the lookup order (system property → environment variable) and the handling of
     * null/empty keys. The test mutates the process environment via reflection only for the
     * duration of the test and restores the original state afterwards.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "SBDTEST_VAR_42";

        // Preserve original state
        String originalProp = System.getProperty(key);
        Map<String, String> originalEnv = getModifiableEnv();

        // Ensure a clean start
        System.clearProperty(key);
        removeEnv(key);

        try {
            // 1. Neither property nor env var set → null
            assertNull(SystemUtilities.getExternalVariable(key));

            // 2. System property set → returns property value
            System.setProperty(key, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(key));

            // 3. Property cleared, env var set → returns env value
            System.clearProperty(key);
            setEnv(key, "envValue");
            assertEquals("envValue", SystemUtilities.getExternalVariable(key));

            // 4. Both set → property wins
            System.setProperty(key, "propValue2");
            setEnv(key, "envValue2");
            assertEquals("propValue2", SystemUtilities.getExternalVariable(key));

            // 5. Null or empty key → null
            assertNull(SystemUtilities.getExternalVariable(null));
            assertNull(SystemUtilities.getExternalVariable(""));
            assertNull(SystemUtilities.getExternalVariable("   "));
        } finally {
            // Restore original state
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
            // Restore original environment map
            setEnvMap(originalEnv);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods to manipulate the environment map via reflection.    */
    /* --------------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnv() throws Exception {
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
        theEnvironmentField.setAccessible(true);
        return (Map<String, String>) theEnvironmentField.get(null);
    }

    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = getModifiableEnv();
        env.put(key, value);
        // Also update the case‑insensitive map used on Windows
        try {
            Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            cienv.put(key, value);
        } catch (NoSuchFieldException ignored) {
            // Not Windows – ignore
        }
    }

    private static void removeEnv(String key) throws Exception {
        Map<String, String> env = getModifiableEnv();
        env.remove(key);
        try {
            Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            cienv.remove(key);
        } catch (NoSuchFieldException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void setEnvMap(Map<String, String> newEnv) throws Exception {
        // Replace the internal map with a copy of the original (unmodifiable wrapper)
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
        theEnvironmentField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvironmentField.get(null);
        env.clear();
        env.putAll(newEnv);

        try {
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            cienv.clear();
            cienv.putAll(newEnv);
        } catch (NoSuchFieldException ignored) {
        }
    }
}
