package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import java.security.Permission;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getSystemTimeZone_Test {

    /**
     * Holds the original value of the "TZ" environment variable (may be {@code null}).
     */
    private static String originalTZ;

    /**
     * Saves the original environment variable before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        originalTZ = System.getenv("TZ");
    }

    /**
     * Restores the original "TZ" value after each test to avoid side‑effects.
     */
    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or remove it if it was not set)
        setEnv("TZ", originalTZ);
        // Ensure any custom SecurityManager is cleared
        System.setSecurityManager(null);
    }

    /**
     * Clears any modifications made to the environment after all tests.
     */
    @AfterAll
    static void teardownAfterAll() {
        // Ensure the environment is exactly as it was before the suite started
        setEnv("TZ", originalTZ);
    }

    /**
     * Test that when the {@code TZ} environment variable is present and contains a valid
     * time‑zone ID, {@link SystemUtilities#getSystemTimeZone()} returns that zone.
     */
    @Test
    void testGetSystemTimeZone_WithValidTZ() {
        setEnv("TZ", "UTC");
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz, "TimeZone should never be null");
        assertEquals("UTC", tz.getID(), "Expected the TZ environment variable to be honoured");
    }

    /**
     * Test that when the {@code TZ} environment variable is not defined, the method falls back
     * to {@link TimeZone#getDefault()}.
     */
    @Test
    void testGetSystemTimeZone_NoTZ() {
        // remove the variable
        setEnv("TZ", null);
        TimeZone expected = TimeZone.getDefault();
        TimeZone actual = SystemUtilities.getSystemTimeZone();
        assertNotNull(actual, "TimeZone should never be null");
        assertEquals(expected, actual, "Expected default TimeZone when TZ is absent");
    }

    /**
     * Test that an invalid {@code TZ} value does not cause an exception and results in the
     * default TimeZone (the JDK returns a GMT zone for unknown IDs, which is acceptable).
     */
    @Test
    void testGetSystemTimeZone_WithInvalidTZ() {
        setEnv("TZ", "THIS_IS_NOT_A_TIMEZONE");
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz, "TimeZone should never be null");
        // The JDK maps unknown IDs to "GMT"
        assertEquals(TimeZone.getTimeZone("GMT").getID(), tz.getID(), "Invalid TZ should resolve to GMT (or default) without throwing");
    }

    /**
     * Sets or removes an environment variable for the current JVM using reflection.
     * This works on both Windows (ProcessEnvironment$Variable) and Unix (the
     * unmodifiable map wrapper) implementations.
     *
     * @param key   the environment variable name; may be {@code null} to clear all changes
     * @param value the value to set; if {@code null} the variable is removed
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) {
        try {
            // Get the environment map (the one returned by System.getenv())
            Map<String, String> env = System.getenv();
            // The map is usually an unmodifiable wrapper; we need to get the underlying modifiable map.
            Class<?> envClass = env.getClass();
            // For the typical JDK implementation the map is a java.util.Collections$UnmodifiableMap
            // whose field "m" holds the actual modifiable map.
            Field field = null;
            while (envClass != null) {
                try {
                    field = envClass.getDeclaredField("m");
                    field.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                    envClass = envClass.getSuperclass();
                }
            }
            if (field != null) {
                Map<String, String> modifiable = (Map<String, String>) field.get(env);
                if (value == null) {
                    modifiable.remove(key);
                } else {
                    modifiable.put(key, value);
                }
            } else {
                // Fallback for newer JDKs where the internal map is stored in a field named
                // "theCaseInsensitiveEnvironment" (Windows) or "theUnmodifiableEnvironment" (Unix).
                try {
                    Field caseInsensitive = Class.forName("java.lang.ProcessEnvironment").getDeclaredField("theCaseInsensitiveEnvironment");
                    caseInsensitive.setAccessible(true);
                    Map<String, String> ciEnv = (Map<String, String>) caseInsensitive.get(null);
                    if (value == null) {
                        ciEnv.remove(key);
                    } else {
                        ciEnv.put(key, value);
                    }
                } catch (Exception ignored) {
                    // If everything fails we simply do nothing; the test will run with the original env.
                }
            }
        } catch (Exception e) {
            // In case of any reflection failure, rethrow as a runtime exception to fail the test suite.
            throw new RuntimeException("Unable to set environment variable for test", e);
        }
    }

    /**
     * Empty string or whitespace‑only TZ values are treated as invalid.
     * The JDK's {@code TimeZone.getTimeZone("")} returns GMT, which is the expected result.
     *
     * @param tzValue the value to set for the TZ environment variable
     */
    @ParameterizedTest(name = "TZ=\"{0}\" should resolve to GMT")
    @ValueSource(strings = { "", " ", "   ", "\t", "\n" })
    void testGetSystemTimeZone_WithEmptyOrWhitespaceTZ(String tzValue) {
        setEnv("TZ", tzValue);
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz, "TimeZone should never be null");
        assertEquals(TimeZone.getTimeZone("GMT").getID(), tz.getID(), "Empty or whitespace TZ should resolve to GMT");
    }

    /**
     * A valid ID surrounded by whitespace is not trimmed by {@code TimeZone.getTimeZone},
     * therefore it falls back to GMT.
     */
    @Test
    void testGetSystemTimeZone_WithWhitespaceAroundValidID() {
        // leading & trailing space
        setEnv("TZ", " UTC ");
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz, "TimeZone should never be null");
        assertEquals(TimeZone.getTimeZone("GMT").getID(), tz.getID(), "Whitespace‑wrapped ID should resolve to GMT");
    }

    /**
     * Simulate {@code TimeZone.getTimeZone} throwing an unchecked exception.
     * The method catches {@code Exception} and should return {@link TimeZone#getDefault()}.
     */
    @Test
    void testGetSystemTimeZone_TimeZoneGetTimeZoneThrows() {
        // any non‑null value triggers the call
        setEnv("TZ", "UTC");
        try (MockedStatic<TimeZone> mocked = mockStatic(TimeZone.class)) {
            // Force an exception when getTimeZone is invoked
            mocked.when(() -> TimeZone.getTimeZone(anyString())).thenThrow(new RuntimeException("simulated failure"));
            // The fallback should be the JVM default
            TimeZone expected = TimeZone.getDefault();
            TimeZone actual = SystemUtilities.getSystemTimeZone();
            assertNotNull(actual, "TimeZone should never be null even when getTimeZone throws");
            assertEquals(expected, actual, "When TimeZone.getTimeZone throws, the method must return the default zone");
        }
    }

    /**
     * When a {@link SecurityManager} denies access to environment variables,
     * {@code System.getenv("TZ")} throws {@link SecurityException}.
     * The method does not catch this exception, so it should propagate.
     */
    @Test
    void testGetSystemTimeZone_SecurityManagerDeniesEnvAccess() {
        // Install a SecurityManager that blocks getenv
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Block any attempt to read environment variables
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables denied");
                }
                // Allow everything else
            }
        });
        // The call should now throw SecurityException
        assertThrows(SecurityException.class, SystemUtilities::getSystemTimeZone, "Expected SecurityException when SecurityManager blocks getenv");
    }
}
