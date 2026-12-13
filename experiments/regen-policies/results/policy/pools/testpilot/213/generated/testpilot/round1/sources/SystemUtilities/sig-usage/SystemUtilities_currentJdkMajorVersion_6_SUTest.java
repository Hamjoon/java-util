package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SUTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Preserve original java.version property
        String original = System.getProperty("java.version");

        try {
            // 1. Modern version string "17.0.2" -> major 17
            System.setProperty("java.version", "17.0.2");
            assertEquals("Expected major version 17 for java.version=17.0.2",
                         17, SystemUtilities.currentJdkMajorVersion());

            // 2. Legacy version string "1.8.0_271" -> major 8
            System.setProperty("java.version", "1.8.0_271");
            assertEquals("Expected major version 8 for java.version=1.8.0_271",
                         8, SystemUtilities.currentJdkMajorVersion());

            // 3. Simple version string "11" -> major 11
            System.setProperty("java.version", "11");
            assertEquals("Expected major version 11 for java.version=11",
                         11, SystemUtilities.currentJdkMajorVersion());

            // 4. Unusual but valid format "9-ea" -> major 9
            System.setProperty("java.version", "9-ea");
            assertEquals("Expected major version 9 for java.version=9-ea",
                         9, SystemUtilities.currentJdkMajorVersion());

        } finally {
            // Restore original property (or clear if it was not set)
            if (original != null) {
                System.setProperty("java.version", original);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
