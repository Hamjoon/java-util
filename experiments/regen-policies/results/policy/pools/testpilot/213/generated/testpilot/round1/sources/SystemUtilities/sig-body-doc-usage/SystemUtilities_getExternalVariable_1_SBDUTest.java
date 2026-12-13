package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBDUTest {

    @Test
    public void testGetExternalVariable() {
        // ---- 1. System property takes precedence over environment variable ----
        final String key = "TEST_VAR_FOR_SYSTEMUTILITIES";
        final String propValue = "propertyValue";
        // Ensure clean state
        System.clearProperty(key);
        // Set system property
        System.setProperty(key, propValue);
        // Even if an environment variable with the same name existed, the property should win
        String result = SystemUtilities.getExternalVariable(key);
        assertEquals("System property should be returned when present", propValue, result);
        // Clean up
        System.clearProperty(key);

        // ---- 2. Fallback to environment variable when property is absent ----
        // Choose a common environment variable that is almost always present
        final String envKey = "HOME"; // on Unix/macOS; on Windows HOME may be absent but USERPROFILE is common
        String expectedEnv = System.getenv(envKey);
        if (expectedEnv == null) {
            // Try an alternative that is likely present on Windows
            final String altEnvKey = "USERPROFILE";
            expectedEnv = System.getenv(altEnvKey);
            assertNotNull("Neither HOME nor USERPROFILE environment variable is set; cannot perform test", expectedEnv);
            // Use the alternative key for the test
            result = SystemUtilities.getExternalVariable(altEnvKey);
            assertEquals("Should return the environment variable value when no system property is set", expectedEnv, result);
        } else {
            result = SystemUtilities.getExternalVariable(envKey);
            assertEquals("Should return the environment variable value when no system property is set", expectedEnv, result);
        }

        // ---- 3. Return null when neither property nor environment variable is set ----
        final String unknownKey = "UNLIKELY_ENV_VAR_12345_ABCD";
        // Verify that the key truly does not exist
        assertNull("Test assumption failed: environment variable unexpectedly set", System.getenv(unknownKey));
        assertNull("System property unexpectedly set", System.getProperty(unknownKey));
        result = SystemUtilities.getExternalVariable(unknownKey);
        assertNull("Should return null when variable is absent everywhere", result);

        // ---- 4. Empty or null argument returns null ----
        assertNull("Null argument should yield null", SystemUtilities.getExternalVariable(null));
        assertNull("Empty string argument should yield null", SystemUtilities.getExternalVariable(""));
        assertNull("Whitespace-only argument should yield null", SystemUtilities.getExternalVariable("   "));
    }
}
