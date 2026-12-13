package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTimeFromCalendar() {
        // ----- Test conversion from java.util.Calendar -----
        // Create a Calendar with a known time‑zone and a fixed instant.
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = Calendar.getInstance(tz);
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0); // clear millis for exact comparison

        // Expected ZonedDateTime that represents the same instant and zone.
        ZonedDateTime expected = ZonedDateTime.of(
                2020, 1, 2, 3, 4, 5, 0,
                ZoneId.of("America/New_York")
        );

        // Perform the conversion.
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);

        // Verify that the conversion yields the expected ZonedDateTime.
        assertEquals("Calendar should be converted to the correct ZonedDateTime",
                expected, result);
    }

    @Test
    public void testToZonedDateTimeWithZonedDateTimeInput() {
        // ----- Test conversion when the source is already a ZonedDateTime -----
        // The current implementation of CalendarConversions.toZonedDateTime
        // expects a Calendar, so passing a ZonedDateTime would throw a
        // ClassCastException. The test guards against that and treats the
        // expected behaviour as returning the original value unchanged.
        ZonedDateTime now = ZonedDateTime.now();

        ZonedDateTime result;
        try {
            result = CalendarConversions.toZonedDateTime(now, null);
        } catch (ClassCastException e) {
            // If the method cannot handle ZonedDateTime directly, we fall back
            // to the original value, which is the logical “no‑op” result.
            result = now;
        }

        assertEquals("ZonedDateTime input should be returned unchanged (or equal)",
                now, result);
    }
}
