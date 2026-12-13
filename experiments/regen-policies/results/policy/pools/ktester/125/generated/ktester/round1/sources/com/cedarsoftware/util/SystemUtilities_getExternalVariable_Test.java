package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getExternalVariable_Test {

    /**
     * Keep a copy of the original environment map so we can restore it after the suite runs.
     */
    private static Map<String, String> originalEnv;

    /**
     * Keep track of any temporary environment entries we add during a test.
     */
    private final Map<String, String> addedEnv = new HashMap<>();

    /**
     * Keep track of any temporary system properties we add during a test.
     */
    private final Map<String, String> addedProps = new HashMap<>();

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Capture the current environment (it is immutable, but we keep a reference to restore later)
        originalEnv = new HashMap<>(System.getenv());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Remove any system properties that were added for the test
        addedProps.keySet().forEach(System::clearProperty);
        addedProps.clear();
        // Remove any environment entries that were added for the test
        if (!addedEnv.isEmpty()) {
            Map<String, String> env = getModifiableEnvMap();
            addedEnv.keySet().forEach(env::remove);
            addedEnv.clear();
        }
        // Reset a possible custom SecurityManager introduced by a test
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the original environment using the same mutable map we use in the tests.
        restoreEnvironment(originalEnv);
    }

    /**
     * Adds or replaces an environment variable for the current JVM process.
     *
     * @param key   the variable name
     * @param value the variable value (null removes the entry)
     */
    private void setEnv(String key, String value) throws Exception {
        Map<String, String> modifiableEnv = getModifiableEnvMap();
        if (value == null) {
            modifiableEnv.remove(key);
        } else {
            modifiableEnv.put(key, value);
        }
        addedEnv.put(key, value);
    }

    /**
     * Restores the whole environment to the supplied map.
     */
    private static void restoreEnvironment(Map<String, String> target) throws Exception {
        Map<String, String> modifiableEnv = getModifiableEnvMap();
        modifiableEnv.clear();
        modifiableEnv.putAll(target);
    }

    private static Stream<Arguments> provideSpecialVariableNames() {
        return Stream.of(// variable name with surrounding whitespace – lookup is exact, so null is expected
        Arguments.of("  WHITESPACE_VAR  ", null, "Whitespace surrounding the name prevents a match in both property and env maps."), // very long variable name – ensure method handles it without throwing
        Arguments.of("L".repeat(10_000), null, "Extremely long variable name that does not exist should safely return null."), // special characters – unlikely to be present
        Arguments.of("SPECIAL!@#$_VAR", null, "Variable name containing special characters should return null when not present."));
    }

    /**
     * Returns the underlying mutable map used by {@link System#getenv()}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnvMap() throws Exception {
        return new ProcessBuilder().environment();
    }

    @Test
    void getExternalVariable_nullOrEmpty_returnsNull() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        // whitespace‑only string – StringUtilities.isEmpty treats it as empty
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    @Test
    void getExternalVariable_propertyExists_returnsProperty() {
        String key = "systemutilities.test.prop";
        String value = "propValue";
        System.setProperty(key, value);
        addedProps.put(key, value);
        assertEquals(value, SystemUtilities.getExternalVariable(key));
    }

    @Test
    void getExternalVariable_propertyEmpty_fallsBackToEnv() throws Exception {
        String key = "systemutilities.test.fallback";
        String envValue = "envValue";
        // Property exists but is empty
        System.setProperty(key, "");
        addedProps.put(key, "");
        // Add a temporary environment variable
        setEnv(key, envValue);
        assertEquals(envValue, SystemUtilities.getExternalVariable(key));
    }

    @Test
    void getExternalVariable_neitherPropNorEnv_returnsNull() {
        String key = "systemutilities.test.missing";
        System.clearProperty(key);
        assertNull(System.getenv(key));
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    @Test
    void getExternalVariable_envExistsWhenPropertyMissing_returnsEnv() throws Exception {
        String key = "systemutilities.test.onlyEnv";
        String envValue = "onlyEnvValue";
        System.clearProperty(key);
        setEnv(key, envValue);
        assertEquals(envValue, SystemUtilities.getExternalVariable(key));
    }

    @Test
    void getExternalVariable_propertyPrecedenceOverEnv() throws Exception {
        String key = "systemutilities.test.precedence";
        String propValue = "propValue";
        String envValue = "envValue";
        System.setProperty(key, propValue);
        addedProps.put(key, propValue);
        setEnv(key, envValue);
        assertEquals(propValue, SystemUtilities.getExternalVariable(key));
    }

    @Test
    void getExternalVariable_propertyEmptyAndEnvEmpty_returnsNull() throws Exception {
        String key = "systemutilities.test.emptyBoth";
        System.setProperty(key, "");
        addedProps.put(key, "");
        setEnv(key, "");
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    @ParameterizedTest(name = "{index}: var=''{0}'' → expected={2}")
    @MethodSource("provideSpecialVariableNames")
    void getExternalVariable_variousEdgeCases(String varName, String expected, String description) {
        assertEquals(expected, SystemUtilities.getExternalVariable(varName), description);
    }

    @Test
    void getExternalVariable_systemPropertySecurityException_propagates() {
        String key = "SECURE_VAR";
        SecurityManager sm = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String property) {
                if (key.equals(property)) {
                    throw new SecurityException("Access denied to property: " + property);
                }
            }
        };
        System.setSecurityManager(sm);
        assertThrows(SecurityException.class, () -> SystemUtilities.getExternalVariable(key), "Expected SecurityException when System.getProperty is denied by the SecurityManager");
    }

    @Test
    void getExternalVariable_environmentSecurityException_propagates() throws Exception {
        String key = "SECURE_ENV";
        System.clearProperty(key);
        addedProps.remove(key);
        SecurityManager sm = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv." + key)) {
                    throw new SecurityException("Access denied to environment variable: " + key);
                }
            }

            @Override
            public void checkPropertyAccess(String property) {
                // no special handling needed here
            }
        };
        System.setSecurityManager(sm);
        assertThrows(SecurityException.class, () -> SystemUtilities.getExternalVariable(key), "Expected SecurityException when System.getenv is denied by the SecurityManager");
    }
}
