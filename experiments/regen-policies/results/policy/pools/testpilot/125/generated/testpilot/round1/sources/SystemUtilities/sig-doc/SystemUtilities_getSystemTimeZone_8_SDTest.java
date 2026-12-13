package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_8_SDTest {

    @Test
    public void testGetSystemTimeZone() {
        // Preserve the original user.timezone property so we can restore it after the test.
        String originalProperty = System.getProperty("user.timezone");
        try {
            // -----------------------------------------------------------------
            // Scenario 1: The system property "user.timezone" is set to a known value.
            // -----------------------------------------------------------------
            System.setProperty("user.timezone", "UTC");
            TimeZone tzFromProperty = SystemUtilities.getSystemTimeZone();

            assertNotNull("The returned TimeZone should never be null", tzFromProperty);
            assertEquals("When 'user.timezone' is set, the method should honour it",
                    TimeZone.getTimeZone("UTC"), tzFromProperty);

            // -----------------------------------------------------------------
            // Scenario 2: The system property is cleared – the method should fall back
            // to the JVM's default TimeZone.
            // -----------------------------------------------------------------
            System.clearProperty("user.timezone");
            TimeZone tzFromDefault = SystemUtilities.getSystemTimeZone();

            assertNotNull("The returned TimeZone should never be null", tzFromDefault);
            assertEquals("When 'user.timezone' is not set, the method should return the JVM default",
                    TimeZone.getDefault(), tzFromDefault);
        } finally {
            // Restore the original property to avoid side‑effects for other tests.
            if (originalProperty != null) {
                System.setProperty("user.timezone", originalProperty);
            } else {
                System.clearProperty("user.timezone");
            }
        }
    }
}
