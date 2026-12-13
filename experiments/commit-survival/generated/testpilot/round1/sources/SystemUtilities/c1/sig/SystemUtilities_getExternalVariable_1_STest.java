package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_STest {

    @Test
    public void testGetExternalVariable() {
        // Use a unique key to avoid colliding with existing properties or env vars
        final String key = "com.cedarsoftware.util.testGetExternalVariable.uniqueKey";

        // Ensure the key is not present before the test starts
        System.clearProperty(key);
        assertNull("Pre‑condition: property should not exist", System.getProperty(key));

        // 1. When the property is not defined, the utility should return null
        assertNull("When no external variable is defined, result must be null",
                SystemUtilities.getExternalVariable(key));

        // 2. Define a system property and verify the utility returns it
        final String expectedValue = "expectedValue123";
        System.setProperty(key, expectedValue);
        try {
            String actual = SystemUtilities.getExternalVariable(key);
            assertNotNull("Utility should return a non‑null value when the property is set", actual);
            assertEquals("Utility should return the system property value", expectedValue, actual);
        } finally {
            // Clean up the property so it does not affect other tests
            System.clearProperty(key);
        }

        // 3. After clearing the property again, the utility must fall back to null
        assertNull("After clearing the property, result must be null again",
                SystemUtilities.getExternalVariable(key));
    }
}
