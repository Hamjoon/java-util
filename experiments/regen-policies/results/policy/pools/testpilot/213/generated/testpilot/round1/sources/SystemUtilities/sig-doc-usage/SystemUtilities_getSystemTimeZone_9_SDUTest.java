package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_9_SDUTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original default TimeZone so we can restore it after the test.
        TimeZone originalDefault = TimeZone.getDefault();

        try {
            // 1. Verify that the method never returns null.
            TimeZone tz = SystemUtilities.getSystemTimeZone();
            assertNotNull("SystemUtilities.getSystemTimeZone() returned null", tz);

            // 2. By default it should match TimeZone.getDefault().
            assertEquals("Returned TimeZone does not match the JVM default",
                         TimeZone.getDefault(), tz);

            // 3. Change the JVM default TimeZone and ensure the utility reflects the change.
            TimeZone newTz = TimeZone.getTimeZone("GMT");
            TimeZone.setDefault(newTz);

            TimeZone tzAfterChange = SystemUtilities.getSystemTimeZone();
            assertNotNull("SystemUtilities.getSystemTimeZone() returned null after default change", tzAfterChange);
            assertEquals("Returned TimeZone did not reflect the updated JVM default",
                         newTz, tzAfterChange);
        } finally {
            // Restore the original default TimeZone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalDefault);
        }
    }
}
