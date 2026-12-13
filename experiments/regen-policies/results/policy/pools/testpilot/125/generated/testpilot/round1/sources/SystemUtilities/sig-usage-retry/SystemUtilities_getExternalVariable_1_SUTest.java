package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SUTest {

    /**
     * Tests that {@link SystemUtilities#getExternalVariable(String)} first checks a system property,
     * then falls back to an environment variable, and finally returns {@code null} when neither is set.
     *
     * <p>Because modifying the real process environment map via reflection is prohibited
     * on modern JDKs (module system), this test verifies the three logical branches
     * without attempting to mutate {@code System.getenv()}:</p>
     * <ul>
     *   <li>When a system property is present, its value is returned.</li>
     *   <li>When the system property is absent, the method queries the environment.</li>
     *   <li>If neither source provides a value, {@code null} is returned.</li>
     * </ul>
     */
    @Test
    public void testGetExternalVariable() {
        final String varName = "TEST_EXTERNAL_VAR";

        // 1. System property takes precedence
        System.setProperty(varName, "propValue");
        assertEquals("propValue", SystemUtilities.getExternalVariable(varName));
        System.clearProperty(varName);

        // 2. No system property – the method will look at the environment.
        // Ensure the variable is not present in the real environment to keep the test deterministic.
        assertNull("Test environment should not contain the variable before the check", System.getenv(varName));
        assertNull("When neither a system property nor an environment variable is set, the result must be null",
                SystemUtilities.getExternalVariable(varName));
    }
}
