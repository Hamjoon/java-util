package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 *
 * The {@code toLocalDateTime} method is defined to convert a {@link Calendar}
 * instance to a {@link LocalDateTime}.  It does not support direct conversion
 * from a {@code LocalDateTime} instance (the method will attempt to cast the
 * source to {@code Calendar} and throw a {@code ClassCastException}).  This
 * test therefore verifies only the supported conversion path.
 */
public class CalendarConversions_toLocalDateTime_9_STest {

    @Test
    public void testCalendarToLocalDateTime_Utc() {
        // Create a Calendar in UTC with a known date‑time and millisecond precision.
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.JANUARY, 2, 15, 30, 45);
        utcCal.set(Calendar.MILLISECOND, 123);
        // Clear fields that could interfere with the conversion.
        utcCal.clear(Calendar.AM_PM);

        // Expected LocalDateTime (nanoseconds derived from milliseconds).
        LocalDateTime expected = LocalDateTime.of(2023, 1, 2, 15, 30, 45, 123_000_000);

        // Perform the conversion using a dummy Converter (not used for Calendar inputs).
        LocalDateTime actual = CalendarConversions.toLocalDateTime(utcCal, Mockito.mock(Converter.class));

        assertEquals("Conversion from Calendar (UTC) should match expected LocalDateTime",
                     expected, actual);
    }
}
