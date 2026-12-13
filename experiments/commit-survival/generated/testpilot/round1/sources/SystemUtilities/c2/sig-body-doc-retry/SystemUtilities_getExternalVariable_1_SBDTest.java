package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBDTest {

    private Map<String, String> originalEnv;

    @Before
    public void setUp() throws Exception {
        // keep a copy of the original environment
        originalEnv = new HashMap<>(System.getenv());

        // set up the environment for the test: VAR1 present, VAR3 absent
        Map<String, String> newEnv = new HashMap<>(originalEnv);
        newEnv.put("VAR1", "envValue1");
        newEnv.remove("VAR3");
        setEnv(newEnv);

        // set system property for VAR2 (property should win over env)
        System.setProperty("VAR2", "propValue2");
    }

    @After
    public void tearDown() throws Exception {
        // restore the original environment
        setEnv(originalEnv);

        // clear any system properties we added
        System.clearProperty("VAR2");
        System.clearProperty("VAR1");
        System.clearProperty("VAR3");
    }

    @Test
    public void testGetExternalVariable() {
        // VAR1 is only in the environment
        assertEquals("envValue1", SystemUtilities.getExternalVariable("VAR1"));

        // VAR2 is set as a system property – it should take precedence over any env var
        assertEquals("propValue2", SystemUtilities.getExternalVariable("VAR2"));

        // VAR3 is not defined anywhere
        assertNull(SystemUtilities.getExternalVariable("VAR3"));
    }

    /**
     * Reflectively replace the process environment map.
     * Works on both Oracle/OpenJDK 8+ and newer JDKs.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(Map<String, String> newEnv) throws Exception {
        try {
            // For JDK 8 and earlier (and some later implementations)
            Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
            Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            Map<String, String> env = (Map<String, String>) theEnvironmentField.get(null);
            env.clear();
            env.putAll(newEnv);

            // Windows case‑insensitive environment
            try {
                Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironmentField.setAccessible(true);
                Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
                cienv.clear();
                cienv.putAll(newEnv);
            } catch (NoSuchFieldException ignored) {
                // not a Windows JVM – ignore
            }
        } catch (ClassNotFoundException | NoSuchFieldException e) {
            // For JDK 9+ where ProcessEnvironment is encapsulated, modify the unmodifiable map returned by System.getenv()
            Map<String, String> env = System.getenv();
            Class<?> envClass = env.getClass();

            // The underlying map is stored in a field named "m"
            Field m = envClass.getDeclaredField("m");
            m.setAccessible(true);
            Object obj = m.get(env);
            Map<String, String> modifiableEnv = (Map<String, String>) obj;
            modifiableEnv.clear();
            modifiableEnv.putAll(newEnv);
        }
    }
}
