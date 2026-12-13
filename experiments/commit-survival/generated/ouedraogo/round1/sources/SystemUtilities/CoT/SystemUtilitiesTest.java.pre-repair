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

    /*** Helper methods to manipulate the process environment (reflection) ***/
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map of environment variables
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        // For most JDKs the map is a java.util.Collections$UnmodifiableMap that wraps a mutable map called "m"
        Field mField = null;
        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Object mutableEnv = mField.get(env);
            Map<String, String> modifiable = (Map<String, String>) mutableEnv;
            if (value == null) {
                modifiable.remove(key);
            } else {
                modifiable.put(key, value);
            }
        } else {
            // Fallback for other implementations (e.g., ProcessEnvironment on Windows)
            Field theCaseInsensitiveEnvironment = null;
            try {
                Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
                theCaseInsensitiveEnvironment = pe.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironment.setAccessible(true);
                Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
                if (value == null) {
                    cienv.remove(key);
                } else {
                    cienv.put(key, value);
                }
            } catch (ClassNotFoundException ignored) {
                // If we cannot locate the internal class, try to modify the env map directly (unlikely)
                if (value == null) {
                    ((Map<String, String>) env).remove(key);
                } else {
                    ((Map<String, String>) env).put(key, value);
                }
            }
        }
    }

    private static final String TEST_KEY = "SYSTEM_UTILITIES_TEST_KEY";
    private static final String TEST_VALUE_PROPERTY = "propertyValue";
    private static final String TEST_VALUE_ENV = "envValue";

    @Before
    public void cleanUpBefore() throws Exception {
        System.clearProperty(TEST_KEY);
        setEnv(TEST_KEY, null);
    }

    @After
    public void cleanUpAfter() throws Exception {
        System.clearProperty(TEST_KEY);
        setEnv(TEST_KEY, null);
    }

    /**
     * Basic test: when a system property is set, the method should return it,
     * regardless of any environment variable.
     */
    @Test
    public void testGetExternalVariable_ReturnsSystemPropertyWhenSet() throws Exception {
        System.setProperty(TEST_KEY, TEST_VALUE_PROPERTY);
        setEnv(TEST_KEY, TEST_VALUE_ENV); // env has a different value

        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Should return the system property value", TEST_VALUE_PROPERTY, result);
    }

    /**
     * When the system property exists but is empty (or null‑ish), the method
     * should fall back to the environment variable.
     */
    @Test
    public void testGetExternalVariable_FallsBackToEnvWhenPropertyEmpty() throws Exception {
        System.setProperty(TEST_KEY, ""); // empty string considered “empty”
        setEnv(TEST_KEY, TEST_VALUE_ENV);

        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Should fall back to environment variable when property is empty", TEST_VALUE_ENV, result);
    }

    /**
     * If neither a system property nor an environment variable is present,
     * the method must return {@code null}.
     */
    @Test
    public void testGetExternalVariable_ReturnsNullWhenNeitherSet() {
        // No property, no env var
        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertNull("Should return null when variable is not defined anywhere", result);
    }

    /**
     * Passing {@code null} as the key causes {@link System#getProperty(String)} to
     * throw a {@link NullPointerException}. The utility method does not catch it,
     * so the exception should propagate.
     */
    @Test(expected = NullPointerException.class)
    public void testGetExternalVariable_NullArgumentThrowsNPE() {
        SystemUtilities.getExternalVariable(null);
    }

    /**
     * An empty string as a key is a legal argument for {@code System.getProperty}
     * and {@code System.getenv}. The method should simply return {@code null}
     * when no such entries exist.
     */
    @Test
    public void testGetExternalVariable_EmptyStringKeyReturnsNull() {
        String result = SystemUtilities.getExternalVariable("");
        assertNull("Empty key with no associated property or env should return null", result);
    }

    /**
     * Verify that the method prefers the system property over the environment
     * variable when both are present and non‑empty.
     */
    @Test
    public void testGetExternalVariable_PropertyOverridesEnv() throws Exception {
        System.setProperty(TEST_KEY, TEST_VALUE_PROPERTY);
        setEnv(TEST_KEY, TEST_VALUE_ENV);

        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("System property should take precedence over environment variable", TEST_VALUE_PROPERTY, result);
    }

    /**
     * When the system property is {@code null} (i.e., not defined) but an
     * environment variable exists, the method must return the environment
     * variable's value.
     */
    @Test
    public void testGetExternalVariable_UsesEnvWhenPropertyAbsent() throws Exception {
        // No system property
        setEnv(TEST_KEY, TEST_VALUE_ENV);

        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Should return environment variable when property is absent", TEST_VALUE_ENV, result);
    }

    /**
     * Edge case: both system property and environment variable are present but
     * the property value is whitespace only. Assuming {@link StringUtilities#isEmpty}
     * treats whitespace as non‑empty (the typical implementation checks only for null
     * or length == 0), the method will return the whitespace string.
     * This test documents the current observed behaviour.
     */
    @Test
    public void testGetExternalVariable_PropertyWhitespaceIsReturned() throws Exception {
        System.setProperty(TEST_KEY, "   "); // whitespace, not empty per typical StringUtilities
        setEnv(TEST_KEY, TEST_VALUE_ENV);

        String result = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Whitespace property should be returned as‑is", "   ", result);
    }
}
