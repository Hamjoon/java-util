package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_9_STest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original default TimeZone so we can restore it after the test.
        TimeZone originalDefault = TimeZone.getDefault();

        try {
            // Choose a distinct, non‑default time zone for the test.
            TimeZone testZone = TimeZone.getTimeZone("GMT+02:00");
            // Ensure the test zone is actually different from the original default to make the test meaningful.
            if (testZone.equals(originalDefault)) {
                // If the original default already matches the test zone, pick another one.
                testZone = TimeZone.getTimeZone("GMT-05:00");
            }

            // Set the JVM's default time zone to the test zone.
            TimeZone.setDefault(testZone);

            // Invoke the method under test.
            TimeZone result = SystemUtilities.getSystemTimeZone();

            // Verify that a non‑null TimeZone is returned.
            assertNotNull("The returned TimeZone should not be null.", result);

            // Verify that the returned TimeZone matches the JVM's default.
            assertEquals("SystemUtilities.getSystemTimeZone() should return the current default TimeZone.",
                         testZone, result);

            // Additionally, verify that the IDs are identical (covers possible subclass differences).
            assertEquals("TimeZone IDs should match.", testZone.getID(), result.getID());
        } finally {
            // Restore the original default TimeZone to avoid side effects on other tests.
            TimeZone.setDefault(originalDefault);
        }
    }
}
