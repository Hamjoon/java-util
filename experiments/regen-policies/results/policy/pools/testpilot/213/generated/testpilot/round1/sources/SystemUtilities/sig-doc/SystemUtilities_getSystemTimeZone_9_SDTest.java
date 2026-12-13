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
            //    should honour that value.
            // -----------------------------------------------------------------
            System.setProperty("user.timezone", "GMT");
            TimeZone tzFromMethod = SystemUtilities.getSystemTimeZone();
            assertNotNull("Returned TimeZone should not be null when property is set", tzFromMethod);
            assertEquals("TimeZone ID should match the value of the user.timezone property",
                         "GMT", tzFromMethod.getID());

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
