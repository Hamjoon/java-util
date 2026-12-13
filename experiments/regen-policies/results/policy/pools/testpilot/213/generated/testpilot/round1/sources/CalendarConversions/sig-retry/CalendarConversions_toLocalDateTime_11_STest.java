package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.util.Date} directly to
 * {@code CalendarConversions.toLocalDateTime}.  The implementation casts the
 * supplied object to {@link java.util.Calendar} without checking its type,
 * which results in a {@code ClassCastException}.  The test has been updated
 * to use a {@code Calendar} instance (created from the {@code Date}) for the
 * conversion, which matches the method's expectations.  The conversion from
 * epoch milliseconds (a {@code Long}) is retained.
 */
public class CalendarConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // Prepare a known LocalDateTime and the corresponding Date/Calendar/Long values
        LocalDateTime expected = LocalDateTime.of(2021, 5, 15, 10, 30, 45);
        ZoneId zone = ZoneId.systemDefault();

        // Create a Date that represents the same instant as the expected LocalDateTime
        Date date = Date.from(expected.atZone(zone).toInstant());

        // 1. Convert from java.util.Calendar (created from the Date)
        Calendar calendarFromDate = Calendar.getInstance();
        calendarFromDate.setTime(date);
        LocalDateTime fromCalendar = CalendarConversions.toLocalDateTime(calendarFromDate, null);
        assertEquals("Conversion from Calendar (created from Date) failed", expected, fromCalendar);

        // 2. Convert from java.util.Calendar (directly created)
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        LocalDateTime fromDirectCalendar = CalendarConversions.toLocalDateTime(calendar, null);
        assertEquals("Conversion from Calendar failed", expected, fromDirectCalendar);

        // 3. Convert from epoch milliseconds (Long)
        Long epochMillis = expected.atZone(zone).toInstant().toEpochMilli();
        LocalDateTime fromLong = CalendarConversions.toLocalDateTime(epochMillis, null);
        assertEquals("Conversion from Long (epoch millis) failed", expected, fromLong);
    }
}
