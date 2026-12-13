package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_SBUTest {

    @Test
    public void testGetExternalVariable() {
        // 1. Null or empty argument should return null
        assertNull("Null argument must return null", SystemUtilities.getExternalVariable(null));
        assertNull("Empty string argument must return null", SystemUtilities.getExternalVariable(""));

        // 2. When a system property is defined it should be returned, even if an env var of the same name exists.
        String propName = "test.prop." + UUID.randomUUID();
        String propValue = "propertyValue";
        System.setProperty(propName, propValue);
        try {
            String result = SystemUtilities.getExternalVariable(propName);
            assertEquals("Should return the system property value", propValue, result);
        } finally {
            System.clearProperty(propName);
        }

        // 3. When neither a system property nor an environment variable exists, the method must return null.
        String unknownName = "test.unknown." + UUID.randomUUID();
        assertNull("Unknown variable should yield null", SystemUtilities.getExternalVariable(unknownName));
    }
}
