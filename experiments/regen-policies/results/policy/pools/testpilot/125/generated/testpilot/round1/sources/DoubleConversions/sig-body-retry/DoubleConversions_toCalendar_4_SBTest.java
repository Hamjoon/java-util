package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange
        double seconds = 12345.678;                     // input seconds
        long expectedMillis = (long) (seconds * 1000); // 12 345 678 ms

        // Force the JVM default time‑zone to UTC so the Converter (which uses the default
        // time‑zone when no explicit one is supplied) behaves deterministically.
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // Use a real Converter instance – no need to mock the internal Options class.
            Converter converter = new Converter();

            // Act
            Calendar result = DoubleConversions.toCalendar(seconds, converter);

            // Assert
            assertNotNull("Resulting Calendar should not be null", result);
            assertEquals("Calendar should use the supplied UTC time zone",
                    utc, result.getTimeZone());
            assertEquals("Calendar should represent the correct epoch milliseconds",
                    expectedMillis, result.getTimeInMillis());
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalDefault);
        }
    }
}
