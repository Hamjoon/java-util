package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemUtilitiesTest {

    private static final String TEST_KEY = "SYSTEM_UTILITIES_TEST_KEY";

    /** Keep a snapshot of the original environment so we can restore it after each test. */
    private Map<String, String> originalEnv;

    /** Keep a snapshot of the original system property value (if any). */
    private String originalProperty;

    @Before
    public void setUp() throws Exception {
        // Save original environment variables (shallow copy – values are immutable strings)
        originalEnv = new HashMap<>(System.getenv());

        // Save original system property (may be null)
        originalProperty = System.getProperty(TEST_KEY);
    }

    @After
    public void tearDown() throws Exception {
        // Restore original system property
        if (originalProperty != null) {
            System.setProperty(TEST_KEY, originalProperty);
        } else {
            System.clearProperty(TEST_KEY);
        }

        // Restore original environment variables
        setEnv(originalEnv);
    }

    /**
     * Helper that uses reflection to replace the internal unmodifiable environment map
     * with the supplied map. Works on Oracle/OpenJDK implementations.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(Map<String, String> newEnv) throws Exception {
        // The environment map returned by System.getenv() is an unmodifiable map.
        // We need to replace its internal "m" field (the actual mutable map).
        Map<String, String> env = System.getenv();

        Class<?> envClass = env.getClass();

        // For the typical Collections$UnmodifiableMap implementation
        Field mField = null;
        try {
            mField = envClass.getDeclaredField("m");
        } catch (NoSuchFieldException e) {
            // On some JDKs (e.g., Windows) the class may be ProcessEnvironment$Variable$Map
            // which also contains a field named "m". In that case we fall back to the
            // "theCaseInsensitiveEnvironment" field.
            Field[] fields = envClass.getDeclaredFields();
            for (Field f : fields) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mField = f;
                    break;
                }
            }
        }

        if (mField == null) {
            throw new IllegalStateException("Unable to locate the mutable environment map field");
        }

        mField.setAccessible(true);
        Map<String, String> mutableEnv = (Map<String, String>) mField.get(env);
        mutableEnv.clear();
        mutableEnv.putAll(newEnv);
    }

    /**
     * Helper that adds or overrides a single environment variable for the duration of a test.
     */
    private void putEnv(String key, String value) throws Exception {
        Map<String, String> modifiable = new HashMap<>(System.getenv());
        if (value == null) {
            modifiable.remove(key);
        } else {
            modifiable.put(key, value);
        }
        setEnv(modifiable);
    }

    @Test
    public void testGetExternalVariable_UsesSystemPropertyWhenPresent() throws Exception {
        // Arrange
        System.setProperty(TEST_KEY, "propertyValue");
        // Ensure there is no conflicting environment variable
        putEnv(TEST_KEY, null);

        // Act
        String result = SystemUtilities.getExternalVariable(TEST_KEY);

        // Assert
        assertEquals("Should return the system property value when it is set", "propertyValue", result);
    }

    @Test
    public void testGetExternalVariable_FallsBackToEnvWhenPropertyMissing() throws Exception {
        // Arrange
        System.clearProperty(TEST_KEY);
        putEnv(TEST_KEY, "envValue");

        // Act
        String result = SystemUtilities.getExternalVariable(TEST_KEY);

        // Assert
        assertEquals("Should return the environment variable when system property is missing", "envValue", result);
    }

    @Test
    public void testGetExternalVariable_ReturnsNullWhenNeitherSet() throws Exception {
        // Arrange
        System.clearProperty(TEST_KEY);
        putEnv(TEST_KEY, null);

        // Act
        String result = SystemUtilities.getExternalVariable(TEST_KEY);

        // Assert
        assertNull("Should return null when neither system property nor env var is defined", result);
    }

    @Test
    public void testGetExternalVariable_ReturnsNullWhenEmptyString() throws Exception {
        // Arrange: System property is an empty string
        System.setProperty(TEST_KEY, "");
        putEnv(TEST_KEY, null); // no env var

        // Act
        String result = SystemUtilities.getExternalVariable(TEST_KEY);

        // Assert
        assertNull("Empty string should be treated as not set and result in null", result);
    }

    @Test
    public void testGetExternalVariable_PrefersPropertyOverEnvEvenIfEnvIsSet() throws Exception {
        // Arrange
        System.setProperty(TEST_KEY, "propValue");
        putEnv(TEST_KEY, "envValue");

        // Act
        String result = SystemUtilities.getExternalVariable(TEST_KEY);

        // Assert
        assertEquals("System property should take precedence over environment variable", "propValue", result);
    }

    @Test
    public void testPrivateConstructor_IsNotInstantiable() throws Exception {
        // Verify that the constructor is private and cannot be invoked without reflection.
        java.lang.reflect.Constructor<SystemUtilities> ctor = SystemUtilities.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));

        // Using reflection we can make it accessible – this is just to ensure it doesn't throw unexpected exceptions.
        ctor.setAccessible(true);
        SystemUtilities instance = ctor.newInstance();
        assertNotNull("Reflection should still be able to create an instance", instance);
    }
}
