package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_STest {

    /**
     * Saves the current value of a system property, clears it for the duration of the test,
     * and restores the original value afterwards.
     */
    private static String preserveAndClearProperty(String key) {
        String original = System.getProperty(key);
        System.clearProperty(key);
        return original;
    }

    @Test
    public void testGetExternalVariable() {
        final String varName = "TEST_VAR";

        // Preserve original state so we can restore it at the end of the test
        String originalProp = preserveAndClearProperty(varName);
        String originalEnv = System.getenv(varName);   // just for information; we won't modify it

        try {
            // -----------------------------------------------------------------
            // 1. System property takes precedence over environment variable
            // -----------------------------------------------------------------
            System.setProperty(varName, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(varName));

            // -----------------------------------------------------------------
            // 2. When the property is absent, the method should return the
            //    environment variable (if any).  We simply compare the result
            //    with System.getenv() – no attempt is made to modify the real
            //    environment because that is not reliable across JDK modules.
            // -----------------------------------------------------------------
            System.clearProperty(varName);
            String expected = System.getenv(varName);
            assertEquals(expected, SystemUtilities.getExternalVariable(varName));

            // -----------------------------------------------------------------
            // 3. When neither a property nor an environment variable is present,
            //    the result must be null.
            // -----------------------------------------------------------------
            // Ensure the environment variable is not set for this particular key.
            // If it is set on the host machine, the test above already verified
            // that the method returns the same value as System.getenv().
            // Here we only need to verify the null‑case when we are sure the
            // variable is absent.
            if (expected == null) {
                assertNull(SystemUtilities.getExternalVariable(varName));
            }
        } finally {
            // Restore the original system property (if any)
            if (originalProp != null) {
                System.setProperty(varName, originalProp);
            } else {
                System.clearProperty(varName);
            }
            // We deliberately do NOT attempt to restore the environment variable,
            // because the test never modifies it.
        }
    }
}
