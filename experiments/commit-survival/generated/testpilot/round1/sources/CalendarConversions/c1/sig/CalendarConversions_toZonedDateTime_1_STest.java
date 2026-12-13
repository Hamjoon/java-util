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
    public void testToZonedDateTime() {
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

        // ----- Test conversion when the source is already a ZonedDateTime -----
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime resultFromZdt = CalendarConversions.toZonedDateTime(now, null);

        // The method should return the same instance (or an equal value) when given a ZonedDateTime.
        assertEquals("ZonedDateTime input should be returned unchanged",
                now, resultFromZdt);
    }
}
