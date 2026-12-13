package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getExternalVariable_1_SBTest {

    @Test
    public void testGetExternalVariable() {
        // -----------------------------------------------------------------
        // 1. When neither a system property nor an environment variable exists,
        //    the method must return null.
        // -----------------------------------------------------------------
        String unknown = "NON_EXISTENT_VAR_1234567890";
        assertNull("Should be null when variable is unknown", SystemUtilities.getExternalVariable(unknown));

        // -----------------------------------------------------------------
        // 2. When a system property is defined, it must be returned even if an
        //    environment variable with the same name also exists.
        // -----------------------------------------------------------------
        String propName = "test.prop.name";
        String propValue = "propertyValue";
        String originalProp = System.getProperty(propName);
        try {
            System.setProperty(propName, propValue);
            // (We cannot guarantee an env var with this name, but the method must prefer the property.)
            assertEquals("Should return the system property value", propValue,
                    SystemUtilities.getExternalVariable(propName));
        } finally {
            // Restore original state
            if (originalProp != null) {
                System.setProperty(propName, originalProp);
            } else {
                System.clearProperty(propName);
            }
        }

        // -----------------------------------------------------------------
        // 3. When the system property is present but empty, the method must fall
        //    back to the environment variable (if any).  We use a well‑known
        //    environment variable that is almost always defined: PATH.
        // -----------------------------------------------------------------
        String envVar = "PATH";
        String envValue = System.getenv(envVar);
        assertNotNull("The test environment must contain a PATH variable", envValue);

        String originalPathProp = System.getProperty(envVar);
        try {
            System.setProperty(envVar, ""); // empty property forces fallback
            assertEquals("Should fall back to the environment variable when property is empty",
                    envValue, SystemUtilities.getExternalVariable(envVar));
        } finally {
            // Restore original property state
            if (originalPathProp != null) {
                System.setProperty(envVar, originalPathProp);
            } else {
                System.clearProperty(envVar);
            }
        }

        // -----------------------------------------------------------------
        // 4. When the system property is defined with a non‑empty value, it must
        //    mask the environment variable.
        // -----------------------------------------------------------------
        try {
            System.setProperty(envVar, "maskedValue");
            assertEquals("System property should mask the environment variable",
                    "maskedValue", SystemUtilities.getExternalVariable(envVar));
        } finally {
            // Clean up
            if (originalPathProp != null) {
                System.setProperty(envVar, originalPathProp);
            } else {
                System.clearProperty(envVar);
            }
        }
    }
}
