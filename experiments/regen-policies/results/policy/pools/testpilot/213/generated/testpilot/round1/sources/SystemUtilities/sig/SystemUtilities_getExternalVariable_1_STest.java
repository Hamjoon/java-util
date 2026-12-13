package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_STest {

    @Test
    public void testGetExternalVariable() {
        // Verify that a system property takes precedence and is returned.
        final String propName = "com.cedarsoftware.testVar";
        final String propValue = "testValue";

        // Preserve any existing value so we don't disturb the environment.
        String original = System.getProperty(propName);
        try {
            System.setProperty(propName, propValue);
            assertEquals("System property should be returned",
                         propValue,
                         SystemUtilities.getExternalVariable(propName));
        } finally {
            // Restore original state.
            if (original != null) {
                System.setProperty(propName, original);
            } else {
                System.clearProperty(propName);
            }
        }

        // Verify that a name that is neither a system property nor an environment
        // variable yields null. The chosen name is highly unlikely to exist.
        final String unknownName = "UNLIKELY_ENV_VAR_12345_ABCD";
        assertNull("Unknown variable should return null",
                   SystemUtilities.getExternalVariable(unknownName));
    }
}
