package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.ZoneId;
import org.mockito.Mockito;

public class CalendarConversions_toZonedDateTime_10_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a Calendar with a known instant and time‑zone
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar calendar = new GregorianCalendar(tz);
        calendar.setTimeInMillis(epochMillis);

        // The Converter argument is not used by the method, but we must supply a non‑null value.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        ZonedDateTime result = CalendarConversions.toZonedDateTime(calendar, mockConverter);

        // Assert: the returned ZonedDateTime must have the same instant and the calendar's zone
        ZonedDateTime expected = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.of("America/New_York"));
        assertEquals("ZoneId should match the calendar's time zone", expected.getZone(), result.getZone());
        assertEquals("Instant should match the calendar's instant", expected.toInstant(), result.toInstant());

        // Additional verification: passing a non‑Calendar object should throw ClassCastException
        try {
            CalendarConversions.toZonedDateTime("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
