package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SBDUTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        String original = System.getProperty("java.specification.version");
        try {
            // Old style version string (Java 8 and earlier)
            System.setProperty("java.specification.version", "1.8");
            assertEquals(8, SystemUtilities.currentJdkMajorVersion());

            // New style version strings (Java 9+)
            System.setProperty("java.specification.version", "9");
            assertEquals(9, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "11");
            assertEquals(11, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "17");
            assertEquals(17, SystemUtilities.currentJdkMajorVersion());

            System.setProperty("java.specification.version", "24");
            assertEquals(24, SystemUtilities.currentJdkMajorVersion());
        } finally {
            if (original != null) {
                System.setProperty("java.specification.version", original);
            } else {
                System.clearProperty("java.specification.version");
            }
        }
    }
}
