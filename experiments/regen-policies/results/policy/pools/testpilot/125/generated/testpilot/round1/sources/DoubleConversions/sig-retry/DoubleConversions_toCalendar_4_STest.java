package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value represented as a Double
        double epochMillis = 1622548800000.0; // 2021-06-01T00:00:00Z

        // Act: convert the Double to a Calendar using a non‑null Converter instance
        Converter converter = new Converter();               // <-- provide a real Converter
        Calendar cal = DoubleConversions.toCalendar(epochMillis, converter);

        // Assert: the Calendar is not null and its time matches the original value
        assertNotNull("The returned Calendar should not be null", cal);
        assertEquals("Calendar time should equal the supplied epoch milliseconds",
                     (long) epochMillis, cal.getTimeInMillis());
    }
}
