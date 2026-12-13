package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SystemUtilities}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>Extraction of the public API (only one method: {@code getExternalVariable(String)})</li>
 *   <li>Basic functional verification (property wins, env‑var fallback, null handling)</li>
 *   <li>Edge‑case and exception scenarios:
 *       <ul>
 *           <li>Null key → {@link NullPointerException}</li>
 *           <li>Empty key → {@code null} result</li>
 *           <li>Property present but empty → fallback to env‑var</li>
 *           <li>Neither property nor env‑var present → {@code null}</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>Because {@code System.getenv()} returns an immutable map, the tests avoid trying to
 * modify the environment.  Instead they rely on a known existing environment variable
 * (e.g. {@code USERNAME} on Windows or {@code USER} on Unix) and verify behaviour
 * by clearing or setting system properties only.</p>
 *
 * <p>All state changes to {@code System.getProperties()} are restored in {@link #tearDown()}
 * to avoid side effects on other tests.</p>
 */
public class SystemUtilitiesTest
{
    /** Keys used throughout the tests – they are deliberately unlikely to clash with real properties. */
    private static final String TEST_KEY = "com.cedarsoftware.util.SystemUtilitiesTest.key";
    private static final String TEST_EMPTY_KEY = "com.cedarsoftware.util.SystemUtilitiesTest.emptyKey";

    /** A known environment variable that is almost always defined on the host OS. */
    private static final String KNOWN_ENV_VAR =
            System.getenv("USERNAME") != null ? "USERNAME" :
            System.getenv("USER") != null ? "USER" :
            "PATH";   // fallback – PATH is guaranteed to exist

    /** Original value of the test property (if any) – restored after each test. */
    private String originalTestPropertyValue;

    /** Original value of the test‑empty property – restored after each test. */
    private String originalEmptyPropertyValue;

    @Before
    public void setUp()
    {
        // Preserve any existing values so we can restore them later.
        originalTestPropertyValue = System.getProperty(TEST_KEY);
        originalEmptyPropertyValue = System.getProperty(TEST_EMPTY_KEY);
    }

    @After
    public void tearDown()
    {
        // Restore original property values (or clear them if they were not set).
        restoreProperty(TEST_KEY, originalTestPropertyValue);
        restoreProperty(TEST_EMPTY_KEY, originalEmptyPropertyValue);
    }

    private void restoreProperty(String key, String value)
    {
        if (value == null)
            System.clearProperty(key);
        else
            System.setProperty(key, value);
    }

    /**
     * Basic happy‑path test: a system property is defined; the method must return it
     * and must not look at the environment variable.
     */
    @Test
    public void testGetExternalVariable_ReturnsSystemPropertyWhenPresent()
    {
        String expected = "propertyValue";
        System.setProperty(TEST_KEY, expected);

        String actual = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Method should return the system property value when it exists.", expected, actual);
    }

    /**
     * Verify that when the system property is missing, the method falls back to the
     * environment variable.
     */
    @Test
    public void testGetExternalVariable_FallsBackToEnvVarWhenPropertyMissing()
    {
        // Ensure the test property is *not* set.
        System.clearProperty(KNOWN_ENV_VAR);

        // The environment variable is guaranteed to exist (see KNOWN_ENV_VAR).
        String envValue = System.getenv(KNOWN_ENV_VAR);
        assertNotNull("The chosen environment variable must be present on the test machine.", envValue);

        String actual = SystemUtilities.getExternalVariable(KNOWN_ENV_VAR);
        assertEquals("Method should return the environment variable value when the property is absent.", envValue, actual);
    }

    /**
     * When both property and environment variable are absent, the method must return {@code null}.
     */
    @Test
    public void testGetExternalVariable_ReturnsNullWhenNeitherExists()
    {
        String unknownKey = "com.cedarsoftware.util.SystemUtilitiesTest.nonexistent";
        System.clearProperty(unknownKey); // make sure no property is set

        String actual = SystemUtilities.getExternalVariable(unknownKey);
        assertNull("Method should return null when neither a property nor an env‑var exists.", actual);
    }

    /**
     * If the supplied key is {@code null}, {@link System#getProperty(String)} throws a
     * {@link NullPointerException}. The utility method does not catch it, so the test
     * expects the exception to propagate.
     */
    @Test(expected = NullPointerException.class)
    public void testGetExternalVariable_NullKeyThrowsNPE()
    {
        SystemUtilities.getExternalVariable(null);
    }

    /**
     * An empty string as a key behaves like a missing key – both {@code System.getProperty}
     * and {@code System.getenv} return {@code null}, therefore the method should return {@code null}.
     */
    @Test
    public void testGetExternalVariable_EmptyKeyReturnsNull()
    {
        String actual = SystemUtilities.getExternalVariable("");
        assertNull("Empty key should result in null return value.", actual);
    }

    /**
     * Property exists but its value is empty (\"\"), which {@code StringUtilities.isEmpty}
     * treats as empty. The method must then fall back to the environment variable.
     */
    @Test
    public void testGetExternalVariable_EmptyPropertyFallsBackToEnv()
    {
        // Set the property to an empty string.
        System.setProperty(TEST_EMPTY_KEY, "");

        // Ensure the environment variable with the same name exists; if not, the test is
        // still valid – the method will return null, which we assert.
        String expected = System.getenv(TEST_EMPTY_KEY); // may be null

        String actual = SystemUtilities.getExternalVariable(TEST_EMPTY_KEY);
        assertEquals("When property value is empty, method should return the env‑var (or null).",
                expected, actual);
    }

    /**
     * Property value is whitespace only – {@code StringUtilities.isEmpty} is assumed to treat
     * such a value as empty (the typical implementation does). The method should therefore
     * fallback to the environment variable.
     *
     * <p>This test is defensive: if the library's {@code isEmpty} does **not** trim, the test
     * will fail, highlighting a discrepancy between expectation and implementation.</p>
     */
    @Test
    public void testGetExternalVariable_WhitespacePropertyFallsBack()
    {
        System.setProperty(TEST_KEY, "   \t  ");

        String expected = System.getenv(TEST_KEY); // most likely null
        String actual = SystemUtilities.getExternalVariable(TEST_KEY);
        assertEquals("Whitespace‑only property should be treated as empty and fallback.", expected, actual);
    }
}
