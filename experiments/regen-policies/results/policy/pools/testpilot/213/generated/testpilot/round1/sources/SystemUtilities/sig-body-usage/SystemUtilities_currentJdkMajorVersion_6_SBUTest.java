package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_currentJdkMajorVersion_6_SBUTest {

    @Test
    public void testCurrentJdkMajorVersion() {
        // Preserve the original property so we can restore it after the test
        String originalSpec = System.getProperty("java.specification.version");
        try {
            String[] specs = {"1.8", "9", "11", "17", "24"};
            int[] expectedMajors = {8, 9, 11, 17, 24};

            for (int i = 0; i < specs.length; i++) {
                System.setProperty("java.specification.version", specs[i]);
                int actual = SystemUtilities.currentJdkMajorVersion();
                assertEquals("Failed for spec version \"" + specs[i] + "\"", expectedMajors[i], actual);
            }
        } finally {
            // Restore the original property (or clear it if it was not set)
            if (originalSpec != null) {
                System.setProperty("java.specification.version", originalSpec);
            } else {
                System.clearProperty("java.specification.version");
            }
        }
    }
}
