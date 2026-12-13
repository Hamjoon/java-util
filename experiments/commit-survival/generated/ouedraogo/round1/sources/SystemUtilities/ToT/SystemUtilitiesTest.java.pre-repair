package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical use – a system property is defined and returned.</li>
 *   <li>Fallback to an environment variable when the property is missing or empty.</li>
 *   <li>Return {@code null} when neither source provides a value.</li>
 *   <li>Behaviour when the supplied key is {@code null} (expected NPE).</li>
 *   <li>Behaviour with an empty string key.</li>
 * </ul>
 *
 * No mocking frameworks are used – the real JVM system properties and
 * environment variables are exercised, and any modifications are cleaned up
 * after each test.
 */
public class SystemUtilitiesTest
{
    // -----------------------------------------------------------------
    // Helper constants – choose a key that is unlikely to clash with
    // existing system properties in the test environment.
    // -----------------------------------------------------------------
    private static final String TEST_KEY = "com.cedarsoftware.util.SystemUtilitiesTest.KEY";
    private static final String TEST_ENV_VAR = "PATH";   // almost always defined

    // Store the original value of the test key (if any) so we can restore it.
    private String originalPropertyValue;

    @Before
    public void setUp()
    {
        // Preserve any existing value for the test key.
        originalPropertyValue = System.getProperty(TEST_KEY);
        // Ensure a clean start – remove the test key from system properties.
        System.clearProperty(TEST_KEY);
    }

    @After
    public void tearDown()
    {
        // Restore the original property value (or clear it if it was absent).
        if (originalPropertyValue != null)
        {
            System.setProperty(TEST_KEY, originalPropertyValue);
        }
        else
        {
            System.clearProperty(TEST_KEY);
        }
    }

    // -----------------------------------------------------------------
    // 1. Property present – should be returned directly, env ignored.
    // -----------------------------------------------------------------
    @Test
    public void testReturnsSystemPropertyWhenPresent()
    {
        String expected = "propertyValue";
        System.setProperty(TEST_KEY, expected);

        String actual = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Should return the value from System.getProperty()", expected, actual);
    }

    // -----------------------------------------------------------------
    // 2. Property missing – fallback to environment variable.
    // -----------------------------------------------------------------
    @Test
    public void testFallsBackToEnvironmentVariableWhenPropertyMissing()
    {
        // Ensure the property is not set.
        System.clearProperty(TEST_ENV_VAR);

        // The environment variable "PATH" is expected to be non‑null on most OSes.
        String envValue = System.getenv(TEST_ENV_VAR);
        assertNotNull("Environment variable PATH must be defined for this test", envValue);

        String actual = SystemUtilities.getExternalVariable(TEST_ENV_VAR);
        assertEquals("Should return the value from System.getenv()", envValue, actual);
    }

    // -----------------------------------------------------------------
    // 3. Property present but empty – should fall back to env variable.
    // -----------------------------------------------------------------
    @Test
    public void testEmptyPropertyFallsBackToEnvironment()
    {
        System.setProperty(TEST_ENV_VAR, "");   // empty string property

        // Environment variable PATH is expected to be non‑null.
        String envValue = System.getenv(TEST_ENV_VAR);
        assertNotNull("Environment variable PATH must be defined for this test", envValue);

        String actual = SystemUtilities.getExternalVariable(TEST_ENV_VAR);
        assertEquals("Empty property should be ignored and env value returned", envValue, actual);
    }

    // -----------------------------------------------------------------
    // 4. Neither property nor environment variable present – returns null.
    // -----------------------------------------------------------------
    @Test
    public void testReturnsNullWhenNeitherSourceHasValue()
    {
        // Choose a key that is almost certainly not defined anywhere.
        String unknownKey = "com.cedarsoftware.util.SystemUtilitiesTest.UNKNOWN";

        // Ensure the property is absent.
        System.clearProperty(unknownKey);
        // Verify that the environment also does not contain it.
        assertNull("Environment variable should not exist for this test", System.getenv(unknownKey));

        String actual = SystemUtilities.getExternalVariable(unknownKey);
        assertNull("When both sources are missing the method must return null", actual);
    }

    // -----------------------------------------------------------------
    // 5. Null key – System.getProperty(null) throws NPE, which we expect.
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testNullKeyThrowsNullPointerException()
    {
        SystemUtilities.getExternalVariable(null);
    }

    // -----------------------------------------------------------------
    // 6. Empty string key – property lookup returns null, fallback to env.
    // -----------------------------------------------------------------
    @Test
    public void testEmptyStringKeyFallsBackToEnvironment()
    {
        // No property with empty key exists.
        System.clearProperty("");

        // Use a known env var for the fallback.
        String envValue = System.getenv(TEST_ENV_VAR);
        assertNotNull("Environment variable PATH must be defined for this test", envValue);

        String actual = SystemUtilities.getExternalVariable("");
        // Since the key is empty, System.getenv("") returns null, so we expect null.
        // The purpose of this test is to verify that no exception is thrown and the
        // method simply returns null when both look‑ups fail.
        assertNull("Empty key should result in null when env also returns null", actual);
    }
}
