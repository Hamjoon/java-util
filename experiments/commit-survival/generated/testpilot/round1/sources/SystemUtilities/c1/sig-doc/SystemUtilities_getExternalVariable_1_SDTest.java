package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The method should return the value of an environment variable if it exists,
 * otherwise the value of a system property, and {@code null} if neither is set.
 */
public class SystemUtilities_getExternalVariable_1_SDTest {

    private static final String VAR_NAME = "SYSTEMUTILITIES_TEST_VAR";

    /**
     * Verifies the lookup order: environment variable → system property → null.
     */
    @Test
    public void testGetExternalVariable() throws Exception {
        // Ensure a clean start
        clearEnv(VAR_NAME);
        System.clearProperty(VAR_NAME);

        // 1. Neither env nor property set → null
        assertNull("Expected null when variable is absent", SystemUtilities.getExternalVariable(VAR_NAME));

        // 2. Only system property set → property value returned
        System.setProperty(VAR_NAME, "propValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // 3. Environment variable set (overrides property) → env value returned
        setEnv(VAR_NAME, "envValue");
        assertEquals("envValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // Clean up
        clearEnv(VAR_NAME);
        System.clearProperty(VAR_NAME);
    }

    /**
     * Inserts or updates an environment variable for the current JVM using reflection.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // The underlying map is a private field inside the unmodifiable map implementation
        Class<?> envClass = env.getClass();

        // For JDK 9+ the map is of type java.util.Collections$UnmodifiableMap
        // It contains a field "m" that holds the mutable map.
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
            // Fallback for older JDKs where the map is a ProcessEnvironment$VariableMap
            mField = env.getClass().getDeclaredField("theCaseInsensitiveEnvironment");
        }
        mField.setAccessible(true);
        Object mutableEnv = mField.get(env);
        if (mutableEnv instanceof Map) {
            ((Map<String, String>) mutableEnv).put(key, value);
        } else {
            // As a last resort, try to modify the internal map of ProcessEnvironment
            Field mapField = mutableEnv.getClass().getDeclaredField("m");
            mapField.setAccessible(true);
            ((Map<String, String>) mapField.get(mutableEnv)).put(key, value);
        }
    }

    /**
     * Removes an environment variable for the current JVM using reflection.
     */
    @SuppressWarnings("unchecked")
    private static void clearEnv(String key) throws Exception {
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
            mField = env.getClass().getDeclaredField("theCaseInsensitiveEnvironment");
        }
        mField.setAccessible(true);
        Object mutableEnv = mField.get(env);
        if (mutableEnv instanceof Map) {
            ((Map<String, String>) mutableEnv).remove(key);
        } else {
            Field mapField = mutableEnv.getClass().getDeclaredField("m");
            mapField.setAccessible(true);
            ((Map<String, String>) mapField.get(mutableEnv)).remove(key);
        }
    }
}
