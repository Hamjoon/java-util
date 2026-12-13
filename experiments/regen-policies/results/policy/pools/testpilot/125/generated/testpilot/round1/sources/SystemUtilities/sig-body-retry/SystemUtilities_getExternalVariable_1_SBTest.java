package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 * All assertions are performed inside a single @Test method as required.
 *
 * The test uses an existing environment variable (PATH) to avoid the need for
 * reflective manipulation of the process environment, which is prohibited
 * by the Java module system on Java 9+.
 */
public class SystemUtilities_getExternalVariable_1_SBTest {

    @Test
    public void testGetExternalVariable() {
        // -----------------------------------------------------------------
        // 1. Verify null / empty input returns null
        // -----------------------------------------------------------------
        assertNull("null argument should return null", SystemUtilities.getExternalVariable(null));
        assertNull("empty string argument should return null", SystemUtilities.getExternalVariable(""));

        // -----------------------------------------------------------------
        // 2. Choose a well‑known environment variable that is present on all
        //    major platforms.  PATH is guaranteed to exist on Windows,
        //    Linux and macOS.
        // -----------------------------------------------------------------
        final String VAR_NAME = "PATH";
        String envValue = System.getenv(VAR_NAME);
        assertNotNull("The test environment must contain a PATH variable", envValue);

        // Ensure no stray system property interferes
        System.clearProperty(VAR_NAME);

        // -----------------------------------------------------------------
        // 3. When no system property is set, the method should return the
        //    environment variable value.
        // -----------------------------------------------------------------
        assertEquals("Should read value from environment when no system property",
                envValue, SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 4. Add a system property – it must take precedence over the env var
        // -----------------------------------------------------------------
        System.setProperty(VAR_NAME, "propValue");
        assertEquals("System property should override environment variable",
                "propValue", SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 5. Remove the property value (set to empty) – fallback to env var again
        // -----------------------------------------------------------------
        System.setProperty(VAR_NAME, "");
        assertEquals("Empty system property should cause fallback to environment variable",
                envValue, SystemUtilities.getExternalVariable(VAR_NAME));

        // -----------------------------------------------------------------
        // 6. Clean‑up
        // -----------------------------------------------------------------
        System.clearProperty(VAR_NAME);
    }
}
