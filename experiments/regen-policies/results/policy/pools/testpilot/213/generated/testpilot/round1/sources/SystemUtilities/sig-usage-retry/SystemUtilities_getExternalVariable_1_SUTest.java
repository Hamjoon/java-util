package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * The method is expected to first look for a system property with the given name.
 * If the property is not present, it should fall back to the environment variable.
 *
 * This test avoids reflective manipulation of the process environment (which is
 * prohibited by the Java module system) by using an existing environment variable
 * for the fallback test and a deliberately unknown name for the “missing key”
 * test.
 */
public class SystemUtilities_getExternalVariable_1_SUTest {

    /**
     * Verifies the three expected behaviours:
     * <ol>
     *   <li>System property takes precedence over an environment variable.</li>
     *   <li>If no system property is present, the environment variable is returned.</li>
     *   <li>If neither exists, {@code null} is returned.</li>
     * </ol>
     */
    @Test
    public void testGetExternalVariable() {
        // -----------------------------------------------------------------
        // 1. Verify that a system property takes precedence over an env var.
        // -----------------------------------------------------------------
        // Choose a key that is guaranteed to exist in the environment on all
        // platforms (e.g., "PATH" on Windows/Linux/macOS).  If for some reason it
        // is missing, the test is skipped rather than failed.
        final String envKey = "PATH";
        Assume.assumeTrue("Environment variable '" + envKey + "' must be present for this test",
                System.getenv(envKey) != null);

        // Set a system property with the same name – this should mask the env var.
        System.setProperty(envKey, "propValue");

        String result = SystemUtilities.getExternalVariable(envKey);
        assertEquals("The system property should be returned when present",
                "propValue", result);

        // Clean up the property for the next part of the test.
        System.clearProperty(envKey);

        // -----------------------------------------------------------------
        // 2. Verify that when no system property exists, the env var is used.
        // -----------------------------------------------------------------
        // No system property is set now, so the method should fall back to the
        // real environment variable.
        result = SystemUtilities.getExternalVariable(envKey);
        assertEquals("The environment variable should be returned when no system property exists",
                System.getenv(envKey), result);

        // -----------------------------------------------------------------
        // 3. Verify that a missing key returns null.
        // -----------------------------------------------------------------
        // Use a key that is extremely unlikely to exist anywhere.
        final String missingKey = "THIS_KEY_SHOULD_NEVER_EXIST_1234567890";
        // Ensure the test environment really does not contain it.
        assertNull("Sanity check – the environment must not contain the test key",
                System.getenv(missingKey));
        assertNull("Sanity check – no system property should be set for the test key",
                System.getProperty(missingKey));

        result = SystemUtilities.getExternalVariable(missingKey);
        assertNull("When neither a system property nor an environment variable exists, null should be returned",
                result);
    }
}
