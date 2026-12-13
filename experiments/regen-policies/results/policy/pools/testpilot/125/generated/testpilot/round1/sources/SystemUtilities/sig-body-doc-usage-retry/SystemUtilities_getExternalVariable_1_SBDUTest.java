package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBDUTest {

    @Test
    public void testGetExternalVariable() {
        final String key = "TEST_VAR_JUNIT";

        // Preserve original system property (environment variables cannot be reliably changed in a unit test)
        String originalProp = System.getProperty(key);

        try {
            // 1. System property present → it is returned (property wins over any env var)
            System.setProperty(key, "propValue");
            assertEquals("propValue", SystemUtilities.getExternalVariable(key));

            // 2. System property cleared → no property, no env var → null returned
            System.clearProperty(key);
            assertNull(SystemUtilities.getExternalVariable(key));

            // 3. Empty variable name → null returned
            assertNull(SystemUtilities.getExternalVariable(""));
        } finally {
            // Restore original system property
            if (originalProp != null) {
                System.setProperty(key, originalProp);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
