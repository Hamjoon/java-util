package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * The single test method verifies:
 * <ul>
 *   <li>System property takes precedence over environment variable.</li>
 *   <li>When the system property is absent, the environment variable is returned.</li>
 *   <li>When neither is present, {@code null} is returned.</li>
 *   <li>An empty or {@code null} variable name also yields {@code null}.</li>
 * </ul>
 */
public class SystemUtilities_getExternalVariable_1_SBUTest {

    @Test
    public void testGetExternalVariable() {
        // Use a well‑known environment variable that is almost always present.
        final String varName = "PATH";

        // Capture the current environment value (may be null on some exotic platforms,
        // but the test logic works either way).
        final String originalEnvValue = System.getenv(varName);

        // -----------------------------------------------------------------
        // 1. System property takes precedence over environment variable
        // -----------------------------------------------------------------
        System.setProperty(varName, "propValue");
        try {
            String result = SystemUtilities.getExternalVariable(varName);
            assertEquals("System property should win over env var", "propValue", result);
        } finally {
            System.clearProperty(varName);
        }

        // -----------------------------------------------------------------
        // 2. Fallback to environment variable when system property missing
        // -----------------------------------------------------------------
        String result = SystemUtilities.getExternalVariable(varName);
        assertEquals("Should return the environment variable when no system property",
                     originalEnvValue, result);

        // -----------------------------------------------------------------
        // 3. Return null when neither property nor env var is present
        // -----------------------------------------------------------------
        // Choose a variable name that is extremely unlikely to exist.
        final String unlikelyVar = "THIS_VARIABLE_SHOULD_NOT_EXIST_1234567890";
        assertNull("When variable is absent everywhere, result must be null",
                   SystemUtilities.getExternalVariable(unlikelyVar));

        // -----------------------------------------------------------------
        // 4. Empty or null variable name returns null
        // -----------------------------------------------------------------
        assertNull("Empty variable name should return null",
                   SystemUtilities.getExternalVariable(""));
        assertNull("Null variable name should return null",
                   SystemUtilities.getExternalVariable(null));
    }
}
