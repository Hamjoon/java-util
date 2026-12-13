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
public class SystemUtilities_getExternalVariable_1_SDTest {

    @Test
    public void testGetExternalVariable() throws Exception {
        final String key = "TEST_VAR_12345";

        // -----------------------------------------------------------------
        // 1. Environment variable takes precedence over system property
        // -----------------------------------------------------------------
        // Ensure a clean start
        System.clearProperty(key);
        removeEnv(key);

        // inject an environment variable via reflection
        setEnv(key, "envValue");

        // the method should return the environment value
        assertEquals("envValue", SystemUtilities.getExternalVariable(key));

        // -----------------------------------------------------------------
        // 2. When the environment variable is absent, the system property is used
        // -----------------------------------------------------------------
        removeEnv(key);                     // delete the env entry we just added
        System.setProperty(key, "propValue");

        // now the method should fall back to the system property
        assertEquals("propValue", SystemUtilities.getExternalVariable(key));

        // -----------------------------------------------------------------
        // 3. When neither is present the method returns null
        // -----------------------------------------------------------------
        System.clearProperty(key);
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    // -----------------------------------------------------------------
    // Helper methods that manipulate the process environment via reflection.
    // These work on both Oracle/OpenJDK 8+ and newer JDKs where the
    // internal maps are stored in java.lang.ProcessEnvironment.
    // -----------------------------------------------------------------
    private static void setEnv(String key, String value) throws Exception {
        try {
            // JDK 9+ (and 8) – ProcessEnvironment holds the mutable maps
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
            Field theEnv = pe.getDeclaredField("theEnvironment");
            theEnv.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> env = (Map<String, String>) theEnv.get(null);
            env.put(key, value);

            // Windows also keeps a case‑insensitive copy
            Field theCiEnv = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            theCiEnv.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) theCiEnv.get(null);
            ciEnv.put(key, value);
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // Older JDKs – System.getenv() returns an unmodifiable map that wraps a
            // mutable map stored in a private field called "m".
            for (Class<?> inner : Collections.class.getDeclaredClasses()) {
                if ("java.util.Collections$UnmodifiableMap".equals(inner.getName())) {
                    Field m = inner.getDeclaredField("m");
                    m.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<String, String> env = (Map<String, String>) m.get(System.getenv());
                    env.put(key, value);
                }
            }
        }
    }

    private static void removeEnv(String key) throws Exception {
        try {
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
            Field theEnv = pe.getDeclaredField("theEnvironment");
            theEnv.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> env = (Map<String, String>) theEnv.get(null);
            env.remove(key);

            Field theCiEnv = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            theCiEnv.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> ciEnv = (Map<String, String>) theCiEnv.get(null);
            ciEnv.remove(key);
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            for (Class<?> inner : Collections.class.getDeclaredClasses()) {
                if ("java.util.Collections$UnmodifiableMap".equals(inner.getName())) {
                    Field m = inner.getDeclaredField("m");
                    m.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<String, String> env = (Map<String, String>) m.get(System.getenv());
                    env.remove(key);
                }
            }
        }
    }
}
