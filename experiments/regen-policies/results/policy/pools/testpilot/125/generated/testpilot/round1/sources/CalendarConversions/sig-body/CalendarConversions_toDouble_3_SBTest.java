package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toDouble(Object, Converter)}.
 */
public class CalendarConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a Calendar set to a known instant (2020‑01‑01T00:00:00Z)
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar calendar = new GregorianCalendar(utc);
        calendar.clear(); // clear all fields
        calendar.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        // Ensure milliseconds are zero
        calendar.set(Calendar.MILLISECOND, 0);

        long epochMillis = calendar.getTimeInMillis(); // milliseconds since epoch
        double expectedSeconds = epochMillis / 1000.0;

        // Act: invoke the conversion (the Converter argument is unused, so a mock is fine)
        Converter mockConverter = Mockito.mock(Converter.class);
        double actualSeconds = CalendarConversions.toDouble(calendar, mockConverter);

        // Assert: the result matches the expected epoch seconds (allowing a tiny delta for double arithmetic)
        assertEquals("Conversion from Calendar to double (epoch seconds) is incorrect",
                expectedSeconds, actualSeconds, 1e-9);
    }
}
