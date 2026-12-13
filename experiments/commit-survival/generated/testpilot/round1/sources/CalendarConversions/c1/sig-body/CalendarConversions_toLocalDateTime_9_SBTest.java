package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toLocalDateTime_9_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ----- Test conversion from java.util.Calendar (UTC) -----
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.clear(); // clear all fields to avoid leftover values
        utcCal.set(2023, Calendar.MARCH, 15, 10, 30, 45);
        utcCal.set(Calendar.MILLISECOND, 123);
        // Expected LocalDateTime (UTC zone, same instant)
        LocalDateTime expectedFromCal = LocalDateTime.of(2023, 3, 15, 10, 30, 45, 123_000_000);
        LocalDateTime actualFromCal = CalendarConversions.toLocalDateTime(utcCal, null);
        assertEquals("Conversion from Calendar (UTC) failed", expectedFromCal, actualFromCal);

        // ----- Test conversion from java.time.ZonedDateTime -----
        ZonedDateTime zoned = ZonedDateTime.of(
                2022, 12, 31, 23, 59, 59, 0,
                ZoneId.of("America/New_York"));
        LocalDateTime expectedFromZoned = zoned.toLocalDateTime();
        LocalDateTime actualFromZoned = CalendarConversions.toLocalDateTime(zoned, null);
        assertEquals("Conversion from ZonedDateTime failed", expectedFromZoned, actualFromZoned);
    }
}
