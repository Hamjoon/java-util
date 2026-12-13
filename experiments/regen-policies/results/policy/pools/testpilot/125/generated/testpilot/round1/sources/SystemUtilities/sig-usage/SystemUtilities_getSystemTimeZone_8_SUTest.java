package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_8_SUTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original default TimeZone so we can restore it after the test.
        TimeZone originalDefault = TimeZone.getDefault();

        try {
            // Set a known default TimeZone.
            TimeZone expected = TimeZone.getTimeZone("GMT");
            TimeZone.setDefault(expected);

            // Invoke the method under test.
            TimeZone actual = SystemUtilities.getSystemTimeZone();

            // Verify that the method returns the current default TimeZone.
            assertNotNull("Returned TimeZone should not be null", actual);
            assertEquals("Returned TimeZone should match the system default", expected, actual);
            // Additional sanity check on the ID.
            assertEquals("TimeZone IDs should be equal", expected.getID(), actual.getID());
        } finally {
            // Restore the original default TimeZone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalDefault);
        }
    }
}
