package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBTest {

    @Test
    public void testGetExternalVariable() {
        // 1. Null or empty argument should return null
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));

        // 2. System property takes precedence over environment variable
        String propName = "test.prop.123";
        String propValue = "propValue";
        System.setProperty(propName, propValue);
        try {
            assertEquals(propValue, SystemUtilities.getExternalVariable(propName));
        } finally {
            System.clearProperty(propName);
        }

        // 3. When no system property is set, the method should fall back to the environment variable
        String envName = "PATH";               // a variable that is almost always present
        System.clearProperty(envName);         // ensure no system property interferes
        String envValue = System.getenv(envName);
        if (envValue != null) {
            assertEquals(envValue, SystemUtilities.getExternalVariable(envName));
        } else {
            // In the unlikely event that PATH is not defined, the method should return null
            assertNull(SystemUtilities.getExternalVariable(envName));
        }
    }
}
