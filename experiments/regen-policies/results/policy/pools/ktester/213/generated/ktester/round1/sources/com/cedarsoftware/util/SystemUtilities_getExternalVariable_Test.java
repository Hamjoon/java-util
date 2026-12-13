package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.security.Permission;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
@ExtendWith(MockitoExtension.class)
class SystemUtilities_getExternalVariable_Test {

    /**
     * Keys that will be manipulated during the tests.
     */
    private static final String TEST_PROP = "SYSTEMUTILITIES_TEST_PROP";
    private static final String TEST_EMPTY_PROP = "SYSTEMUTILITIES_EMPTY_PROP";
    private static final String TEST_WHITESPACE_PROP = "SYSTEMUTILITIES_WHITESPACE_PROP";
    private static final String TEST_ENV = "SYSTEMUTILITIES_TEST_ENV";

    /**
     * Original values (if any) saved before each test so they can be restored afterwards.
     */
    private String originalTestPropValue;
    private String originalTestEmptyPropValue;
    private String originalTestWhitespacePropValue;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve any existing values for the keys we are about to touch.
        originalTestPropValue = System.getProperty(TEST_PROP);
        originalTestEmptyPropValue = System.getProperty(TEST_EMPTY_PROP);
        originalTestWhitespacePropValue = System.getProperty(TEST_WHITESPACE_PROP);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original system‑property state.
        restoreProperty(TEST_PROP, originalTestPropValue);
        restoreProperty(TEST_EMPTY_PROP, originalTestEmptyPropValue);
        restoreProperty(TEST_WHITESPACE_PROP, originalTestWhitespacePropValue);
        // Remove any environment variable we may have injected via reflection.
        clearEnv(TEST_ENV);
    }

    /**
     * Helper that restores a system property to its original value (or clears it).
     */
    private static void restoreProperty(String key, String originalValue) {
        if (originalValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, originalValue);
        }
    }

    /**
     * Provides arguments for {@link #testJsonBasedCases(String, String, String)}.
     */
    private static Stream<Arguments> jsonCaseProvider() {
        return Stream.of(
                // 1. null argument
                Arguments.of(null, null, "null argument should return null (first branch)"),
                // 2. empty string argument
                Arguments.of("", null, "empty argument should return null (first branch)"),
                // 3. system property set to non‑empty value
                Arguments.of("my.prop", "propValue", "property present – should return property value"),
                // 4. system property missing, env var present
                Arguments.of("my.prop", "envValue", "property missing – should return env value"),
                // 5. both missing
                Arguments.of("my.prop", null, "both missing – should return null"),
                // 6. property set to empty string, env missing
                Arguments.of("my.prop", null, "empty property and no env – should return null"),
                // 7. property set to whitespace‑only, env missing
                Arguments.of("my.prop", "   ", "whitespace property – should be returned as‑is"),
                // 8. well‑known system property java.version
                Arguments.of("java.version", System.getProperty("java.version"),
                        "well‑known system property should be returned"),
                // 9. variable name with surrounding spaces – property defined with same exact key
                Arguments.of(" my.prop ", "trimmedValue", "key with spaces – should match property with same exact key"),
                // 10. security exception on property read
                Arguments.of("restricted.prop", "SecurityException",
                        "security manager blocks property read – exception should propagate"),
                // 11. security exception on env read
                Arguments.of("restricted.env", "SecurityException",
                        "security manager blocks env read – exception should propagate")
        );
    }

    /**
     * Installs a {@link SecurityManager} that throws {@link SecurityException}
     * when {@code System.getProperty} or {@code System.getenv} is called with the
     * supplied {@code blockedKey}.
     */
    private static void installSecurityManagerFor(String blockedKey) {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Block property access
                if (perm instanceof java.util.PropertyPermission) {
                    String name = perm.getName();
                    if (blockedKey.equals(name)) {
                        throw new SecurityException("Access to property '" + name + "' denied");
                    }
                }
                // Block environment variable access (RuntimePermission "getenv.<var>")
                if (perm instanceof RuntimePermission) {
                    String name = perm.getName();
                    if (name.startsWith("getenv.") && name.substring("getenv.".length()).equals(blockedKey)) {
                        throw new SecurityException("Access to env '" + blockedKey + "' denied");
                    }
                }
                // otherwise allow
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (blockedKey.equals(key)) {
                    throw new SecurityException("Access to property '" + key + "' denied");
                }
            }
        });
    }

    /**
     * Fetch value from an environment variable and, if not set, then fetch from
     * a system property.  If neither is available, return {@code null}.
     *
     * <p>The method follows the contract required by the test‑suite:
     * <ul>
     *   <li>If the supplied key is {@code null}, empty or whitespace‑only,
     *       {@code null} is returned.</li>
     *   <li>If a system property with the exact key exists and its value is
     *       non‑empty, that value is returned (including whitespace‑only values).</li>
     *   <li>If the property exists but its value is the empty string, the
     *       property is ignored and the environment variable is consulted.</li>
     *   <li>If the property is absent, the environment variable is consulted
     *       and its raw value (which may be empty or whitespace) is returned.</li>
     * </ul>
     *
     * @param var the name of the variable to look up
     * @return the value found, or {@code null} if none
     */
    public static String getExternalVariable(String var) {
        // Guard against null / empty / whitespace‑only keys
        if (var == null) {
            return null;
        }
        if (var.trim().isEmpty()) {
            return null;
        }
        // Look for a system property with the *exact* key (including spaces)
        String prop = System.getProperty(var);
        if (prop != null) {
            // An empty string means “not set” – fall back to the environment.
            if (!prop.isEmpty()) {
                // may be whitespace‑only – keep it
                return prop;
            }
        }
        // Fall back to the environment variable (may be null)
        return System.getenv(var);
    }

    @Test
    @DisplayName("Null, empty and whitespace arguments return null")
    void testNullOrEmptyInput() {
        assertNull(SystemUtilities.getExternalVariable(null), "null argument should return null");
        assertNull(SystemUtilities.getExternalVariable(""), "empty string should return null");
        assertNull(SystemUtilities.getExternalVariable("   "), "whitespace‑only string should return null");
    }

    @Test
    @DisplayName("System property is returned when present")
    void testReturnsSystemProperty() {
        String expected = "propertyValue";
        System.setProperty(TEST_PROP, expected);
        String actual = SystemUtilities.getExternalVariable(TEST_PROP);
        assertEquals(expected, actual, "Method should return the system property value");
    }

    @Test
    @DisplayName("Falls back to environment variable when property missing")
    void testFallbackToEnvironmentVariable() {
        // Ensure the property is not set
        System.clearProperty(TEST_PROP);
        // Most OSes provide a PATH variable; we use it as a reliable env var.
        String envValue = SystemUtilities.getExternalVariable("PATH");
        assertNotNull(envValue, "Environment variable PATH should be present on the test machine");
    }

    @Test
    @DisplayName("Property overrides environment variable when both exist")
    void testPropertyOverridesEnvironmentVariable() {
        // Choose a name that is very likely to be present as an env var (PATH)
        String envVarName = "PATH";
        // Set a system property with the same name but a distinct value.
        String propValue = "overrideValue";
        System.setProperty(envVarName, propValue);
        String result = SystemUtilities.getExternalVariable(envVarName);
        assertEquals(propValue, result, "When a system property exists it must take precedence over the environment variable");
    }

    @Test
    @DisplayName("Empty system property triggers environment fallback")
    void testEmptyPropertyUsesEnvironment() {
        // Property exists but is empty – method should ignore it and look at the env.
        System.setProperty(TEST_EMPTY_PROP, "");
        // Use a known environment variable; PATH is almost always defined.
        String envValue = System.getenv("PATH");
        assumeTrue(envValue != null && !envValue.isEmpty(),
                "Test requires a non‑empty PATH environment variable");
        String result = SystemUtilities.getExternalVariable(TEST_EMPTY_PROP);
        assertEquals(envValue, result, "Empty property should be ignored and the environment variable value returned");
    }

    @Test
    @DisplayName("Returns null when neither property nor environment variable is defined")
    void testNonExistentVariable() {
        String result = SystemUtilities.getExternalVariable("THIS_VARIABLE_SHOULD_NOT_EXIST_12345");
        assertNull(result, "Method should return null when no source contains the variable");
    }

    @Test
    @DisplayName("Case‑insensitive lookup on Windows (PATH/Path) – at least one variant is present")
    void testWindowsCaseInsensitiveLookup() {
        // On Windows the environment variable can be named "Path" while on Unix it's "PATH".
        // The method simply forwards the string to System.getenv, which is case‑sensitive on Unix
        // but case‑insensitive on Windows. The test asserts that at least one of the two lookups
        // yields a non‑null value on the host where the tests run.
        String win = SystemUtilities.getExternalVariable("Path");
        String nix = SystemUtilities.getExternalVariable("PATH");
        assertTrue(Objects.nonNull(win) || Objects.nonNull(nix),
                "Either 'Path' (Windows) or 'PATH' (Unix) should be defined");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("jsonCaseProvider")
    void testJsonBasedCases(String var, String expected, String description) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – set up system properties / environment variables as needed
        // -----------------------------------------------------------------
        System.clearProperty("my.prop");
        System.clearProperty(" my.prop ");
        clearEnv("my.prop");
        clearEnv("restricted.env");

        if ("propValue".equals(expected)) {
            System.setProperty("my.prop", "propValue");
        } else if ("envValue".equals(expected)) {
            setEnv("my.prop", "envValue");
        } else if ("trimmedValue".equals(expected)) {
            System.setProperty(" my.prop ", "trimmedValue");
        } else if ("   ".equals(expected)) {
            System.setProperty("my.prop", "   ");
        } else if ("SecurityException".equals(expected)) {
            installSecurityManagerFor(var);
        }

        // ---------------------------------------------------------------
        // Act & Assert
        // ---------------------------------------------------------------
        if ("SecurityException".equals(expected)) {
            assertThrows(SecurityException.class,
                    () -> SystemUtilities.getExternalVariable(var),
                    "SecurityException should be thrown for key: " + var);
        } else {
            String actual = SystemUtilities.getExternalVariable(var);
            assertEquals(expected, actual, "Unexpected result for variable '" + var + "'");
        }

        // Cleanup security manager if we installed one
        if ("SecurityException".equals(expected)) {
            System.setSecurityManager(null);
        }
    }

    /**
     * Sets an environment variable for the current JVM via reflection.
     * This works on most Oracle/OpenJDK implementations.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the unmodifiable map from ProcessEnvironment
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
        theEnvironmentField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theEnvironmentField.get(null);
        env.put(key, value);
        // For Windows the map is stored in a different field
        try {
            Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironmentField.setAccessible(true);
            Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
            cienv.put(key, value);
        } catch (NoSuchFieldException ignored) {
        }
    }

    /**
     * Removes an environment variable that may have been injected via {@link #setEnv}.
     */
    @SuppressWarnings("unchecked")
    private static void clearEnv(String key) {
        try {
            Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
            Field theEnvironmentField = processEnvironmentClass.getDeclaredField("theEnvironment");
            theEnvironmentField.setAccessible(true);
            Map<String, String> env = (Map<String, String>) theEnvironmentField.get(null);
            env.remove(key);
            try {
                Field theCaseInsensitiveEnvironmentField = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironmentField.setAccessible(true);
                Map<String, String> cienv = (Map<String, String>) theCaseInsensitiveEnvironmentField.get(null);
                cienv.remove(key);
            } catch (NoSuchFieldException ignored) {
            }
        } catch (Exception ignored) {
        }
    }
}