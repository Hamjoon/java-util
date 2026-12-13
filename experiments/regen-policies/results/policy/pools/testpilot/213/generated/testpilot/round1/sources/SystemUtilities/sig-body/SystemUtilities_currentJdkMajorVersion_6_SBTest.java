package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SBTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Preserve the original property so we can restore it after the test.
        String original = System.getProperty("java.specification.version");
        try {
            // Legacy JDK version string (starts with "1.")
            System.setProperty("java.specification.version", "1.8");
            assertEquals(8, SystemUtilities.currentJdkMajorVersion());

            // Modern JDK version strings (no "1." prefix)
            System.setProperty("java.specification.version", "9");
            assertEquals(9, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "11");
            assertEquals(11, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "17");
            assertEquals(17, SystemUtilities.currentJdkMajorVersion());

            // Another legacy version to ensure the parsing logic works for different values.
            System.setProperty("java.specification.version", "1.7");
            assertEquals(7, SystemUtilities.currentJdkMajorVersion());
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (original != null) {
                System.setProperty("java.specification.version", original);
            } else {
                System.clearProperty("java.specification.version");
            }
        }
    }
}
