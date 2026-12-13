package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

class SystemUtilities_getExternalVariable_Test {

    private static final String TEST_VAR = "TEST_EXTERNAL_VAR";

    /**
     * Value of the environment variable before any test runs – restored after all tests.
     */
    private static String originalEnvValue;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original environment value (may be null)
        originalEnvValue = System.getenv(TEST_VAR);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test
        System.clearProperty(TEST_VAR);
        try {
            setEnv(TEST_VAR, null);
        } catch (Exception e) {
            fail("Failed to clear environment variable in setup: " + e.getMessage());
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any modifications made by a test
        System.clearProperty(TEST_VAR);
        try {
            setEnv(TEST_VAR, null);
        } catch (Exception e) {
            fail("Failed to clear environment variable in teardown: " + e.getMessage());
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original environment value (if any)
        try {
            setEnv(TEST_VAR, originalEnvValue);
        } catch (Exception e) {
            // If restoration fails we cannot do much; just log
            System.err.println("Failed to restore original env var: " + e.getMessage());
        }
    }

    private static Stream<Arguments> provideMyVarCases() {
        return Stream.of(// 1. property non‑empty, env non‑empty -> property wins
        Arguments.of("propertyValue", "envValue", "propertyValue"), // 2. property empty, env non‑empty -> env used
        Arguments.of("", "envValue", "envValue"), // 3. property null, env non‑empty -> env used
        Arguments.of(null, "envValue", "envValue"), // 4. both non‑empty, property should be preferred
        Arguments.of("propertyValue", "otherEnv", "propertyValue"), // 5. both empty -> null
        Arguments.of("", "", null), // 6. both null -> null
        Arguments.of(null, null, null));
    }

    @Test
    void returnsSystemPropertyWhenSet() {
        // given
        System.setProperty(TEST_VAR, "propValue");
        try {
            // different value to prove precedence
            setEnv(TEST_VAR, "envValue");
        } catch (Exception e) {
            fail("Failed to set env var: " + e.getMessage());
        }
        // when
        String result = SystemUtilities.getExternalVariable(TEST_VAR);
        // then
        assertEquals("propValue", result, "Should return the system property value even when an env var exists");
    }

    @Test
    void returnsEnvVariableWhenPropertyNotSet() {
        // given
        System.clearProperty(TEST_VAR);
        try {
            setEnv(TEST_VAR, "envValue");
        } catch (Exception e) {
            fail("Failed to set env var: " + e.getMessage());
        }
        // when
        String result = SystemUtilities.getExternalVariable(TEST_VAR);
        // then
        assertEquals("envValue", result, "Should fall back to the environment variable when the property is absent");
    }

    @Test
    void returnsNullWhenNeitherSet() {
        // given
        System.clearProperty(TEST_VAR);
        try {
            setEnv(TEST_VAR, null);
        } catch (Exception e) {
            fail("Failed to clear env var: " + e.getMessage());
        }
        // when
        String result = SystemUtilities.getExternalVariable(TEST_VAR);
        // then
        assertNull(result, "Should return null when neither property nor env var is defined");
    }

    @Test
    void returnsNullWhenBothEmpty() {
        // given
        System.setProperty(TEST_VAR, "");
        try {
            setEnv(TEST_VAR, "");
        } catch (Exception e) {
            fail("Failed to set empty env var: " + e.getMessage());
        }
        // when
        String result = SystemUtilities.getExternalVariable(TEST_VAR);
        // then
        assertNull(result, "Should treat empty strings as absent and return null");
    }

    /**
     * Sets or clears an environment variable for the current JVM.
     *
     * <p>This uses reflection to modify the internal mutable map that backs
     * {@link System#getenv()}. It works on the default Oracle/OpenJDK
     * implementations. If the underlying implementation changes, this method
     * may need to be updated.</p>
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to remove the variable
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Obtain the unmodifiable map returned by System.getenv()
        Map<String, String> env = System.getenv();
        // The map is an instance of java.util.Collections$UnmodifiableMap.
        // Its backing mutable map is stored in a private field named "m".
        Class<?> envClass = env.getClass();
        if (!envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            // Fallback: try the old ProcessEnvironment approach (kept for completeness)
            try {
                Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");
                Field theEnvField = peClass.getDeclaredField("theEnvironment");
                theEnvField.setAccessible(true);
                Map<String, String> theEnv = (Map<String, String>) theEnvField.get(null);
                if (value == null) {
                    theEnv.remove(key);
                } else {
                    theEnv.put(key, value);
                }
                // Also handle case‑insensitive map on Windows
                try {
                    Field ciEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
                    ciEnvField.setAccessible(true);
                    Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
                    if (value == null) {
                        ciEnv.remove(key);
                    } else {
                        ciEnv.put(key, value);
                    }
                } catch (NoSuchFieldException ignored) {
                }
                return;
            } catch (ClassNotFoundException ignored) {
                // If we cannot find ProcessEnvironment, continue to the reflection fallback below
            }
        }
        // Access the private "m" field that holds the mutable map.
        Field mField = envClass.getDeclaredField("m");
        mField.setAccessible(true);
        Map<String, String> mutableEnv = (Map<String, String>) mField.get(env);
        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
        // On Windows the environment map is case‑insensitive.  The unmodifiable map
        // returned by System.getenv() already reflects changes, but to be safe we
        // also try to update the case‑insensitive map if it exists.
        try {
            Field ciField = envClass.getDeclaredField("caseInsensitiveEnvironment");
            ciField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) ciField.get(env);
            if (ciEnv != null) {
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            }
        } catch (NoSuchFieldException ignored) {
            // Not a Windows JDK – nothing to do
        }
    }

    @ParameterizedTest(name = "{index}: prop=''{0}'', env=''{1}'' => expected=''{2}''")
    @MethodSource("provideMyVarCases")
    void testGetExternalVariableVarious(String propertyValue, String envValue, String expected) {
        // Arrange
        if (propertyValue != null) {
            System.setProperty("MY_VAR", propertyValue);
        } else {
            System.clearProperty("MY_VAR");
        }
        try {
            setEnv("MY_VAR", envValue);
        } catch (Exception e) {
            fail("Failed to set env var: " + e.getMessage());
        }
        // Act
        String result = SystemUtilities.getExternalVariable("MY_VAR");
        // Assert
        assertEquals(expected, result);
    }

    @Test
    void nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> SystemUtilities.getExternalVariable(null), "Passing null should propagate NullPointerException from System.getProperty");
    }

    @Test
    void emptyStringVariableNameReturnsNull() {
        assertNull(SystemUtilities.getExternalVariable(""), "Empty variable name should result in null (no property nor env)");
    }

    @Test
    void spaceVariableNameReturnsNull() {
        assertNull(SystemUtilities.getExternalVariable(" "), "Variable name consisting of a space should result in null");
    }

    @Test
    void securityExceptionWhenPropertyAccessDenied() {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else (including setSecurityManager)
                    if (perm instanceof RuntimePermission && perm.getName().equals("setSecurityManager")) {
                        return;
                    }
                }

                @Override
                public void checkPropertyAccess(String key) {
                    throw new SecurityException("Property access denied for " + key);
                }
            });
            assertThrows(SecurityException.class, () -> SystemUtilities.getExternalVariable("SECURE_VAR"), "SecurityException from property access should propagate");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void securityExceptionWhenEnvAccessDenied() {
        // Ensure the property is absent so that the method falls back to getenv()
        System.clearProperty("SECURE_ENV");
        try {
            setEnv("SECURE_ENV", "someValue");
        } catch (Exception e) {
            fail("Failed to set env var for security test: " + e.getMessage());
        }
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Deny getenv permission
                    if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                        throw new SecurityException("Env access denied for " + perm.getName());
                    }
                    // Allow setting the security manager itself
                    if (perm instanceof RuntimePermission && perm.getName().equals("setSecurityManager")) {
                        return;
                    }
                }
            });
            assertThrows(SecurityException.class, () -> SystemUtilities.getExternalVariable("SECURE_ENV"), "SecurityException from env access should propagate");
        } finally {
            System.setSecurityManager(original);
        }
    }
}
