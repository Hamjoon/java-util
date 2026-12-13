package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_9_SDTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original user.timezone property so we can restore it later.
        String originalProperty = System.getProperty("user.timezone");

        try {
            // -----------------------------------------------------------------
            // 1) When the system property "user.timezone" is set, the method
            //    should honour that value (or at least produce a zone with the
            //    same offset).  Some JDKs map "GMT" to "Etc/UTC", so we verify
            //    the offset rather than the exact ID.
            // -----------------------------------------------------------------
            System.setProperty("user.timezone", "GMT");
            TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
            assertNotNull("Returned TimeZone should not be null when property is set", tzFromMethod);
            // Both "GMT" and "Etc/UTC" have a raw offset of 0 milliseconds.
            assertEquals("TimeZone should have a zero raw offset when user.timezone=GMT",
                         0, tzFromMethod.getRawOffset());

            // -----------------------------------------------------------------
            // 2) When the property is cleared, the method should fall back to the
            //    JVM's default TimeZone.
            // -----------------------------------------------------------------
            System.clearProperty("user.timezone");
            TimeZone tzDefault = TimeZone.getDefault();
            TimeZone tzFromMethodAfterClear = SystemUtilities.getSystemTimeZone();
            assertNotNull("Returned TimeZone should not be null when property is cleared", tzFromMethodAfterClear);
            assertEquals("When user.timezone is not set, the method should return the JVM default TimeZone",
                         tzDefault.getID(), tzFromMethodAfterClear.getID());

        } finally {
            // Restore the original property value (or clear it if it was not set).
            if (originalProperty != null) {
                System.setProperty("user.timezone", originalProperty);
            } else {
                System.clearProperty("user.timezone");
            }
        }
    }
}
