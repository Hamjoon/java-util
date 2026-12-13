package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.TimeZone;

import static org.junit.Assert.*;

public class SystemUtilities_getSystemTimeZone_8_SDUTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original system property so we can restore it after the test
        String originalUserTimeZone = System.getProperty("user.timezone");
        try {
            // Force a known timezone via the system property
            System.setProperty("user.timezone", "UTC");

            // Invoke the method under test
            TimeZone tz = SystemUtilities.getSystemTimeZone();

            // Verify that a non‑null TimeZone is returned
            assertNotNull("SystemUtilities.getSystemTimeZone() should never return null", tz);

            // The ID returned by TimeZone may be "UTC" or "Etc/UTC" depending on the JDK.
            // Normalise the ID for comparison.
            String tzId = tz.getID();
            if (tzId.startsWith("Etc/")) {
                tzId = tzId.substring(4); // strip the "Etc/" prefix
            }

            assertEquals("The returned TimeZone should reflect the 'user.timezone' system property",
                         "UTC", tzId);
        } finally {
            // Restore the original property (or clear it if it was not set)
            if (originalUserTimeZone != null) {
                System.setProperty("user.timezone", originalUserTimeZone);
            } else {
                System.clearProperty("user.timezone");
            }
        }
    }
}
