package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SBDTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Preserve the original property to avoid side‑effects on other tests
        String original = System.getProperty("java.specification.version");
        try {
            // 1.x style version strings
            System.setProperty("java.specification.version", "1.8");
            assertEquals("Version '1.8' should be parsed as 8", 8, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "1.7");
            assertEquals("Version '1.7' should be parsed as 7", 7, SystemUtilities.currentJdkMajorVersion());

            // Post‑Java‑8 version strings (no leading "1.")
            System.setProperty("java.specification.version", "9");
            assertEquals("Version '9' should be parsed as 9", 9, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "11");
            assertEquals("Version '11' should be parsed as 11", 11, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "17");
            assertEquals("Version '17' should be parsed as 17", 17, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "24");
            assertEquals("Version '24' should be parsed as 24", 24, SystemUtilities.currentJdkMajorVersion());
        } finally {
            // Restore the original property (or clear it if it was not set)
            if (original != null) {
                System.setProperty("java.specification.version", original);
            } else {
                System.clearProperty("java.specification.version");
            }
        }
    }
}
