package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.Arrays;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 *
 * The original test compared {@link TimeZone} objects directly.  Depending on the JDK,
 * {@code TimeZone.getTimeZone("UTC")} can return a zone whose ID is either {@code "UTC"}
 * or {@code "Etc/UTC"}.  Because {@link TimeZone#equals(Object)} compares the zone ID,
 * the assertion failed on platforms that returned {@code "Etc/UTC"}.
 *
 * The fixed test now validates the result by checking the zone ID against the set of
 * acceptable IDs, making the test portable across JDK implementations.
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
            // Accept both possible IDs that the JDK may return for "UTC".
            assertTrue(
                    "When 'user.timezone' is set, the method should honour it and return a UTC zone",
                    Arrays.asList("UTC", "Etc/UTC").contains(tzFromProperty.getID())
            );

            // -----------------------------------------------------------------
            // Scenario 2: The system property is cleared – the method should fall back
            // to the JVM's default TimeZone.
            // -----------------------------------------------------------------
            System.clearProperty("user.timezone");
            TimeZone tzFromDefault = SystemUtilities.getSystemTimeZone();

            assertNotNull("The returned TimeZone should never be null", tzFromDefault);
            // The default zone returned by the method must be the same as TimeZone.getDefault().
            assertEquals(
                    "When 'user.timezone' is not set, the method should return the JVM default",
                    TimeZone.getDefault().getID(),
                    tzFromDefault.getID()
            );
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
