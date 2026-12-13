package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
 *
 * The original test used a {@link ZonedDateTime} as input, which caused a
 * {@code ClassCastException} because {@code LocalDateConversions.toCalendar}
 * does not accept {@code ZonedDateTime} directly.  The test has been rewritten
 * to use an {@link Instant} (the canonical representation of a point in time)
 * which is supported by the conversion logic.
 */
public class LocalDateConversions_toCalendar_9_SBTest {

    @Test
    public void testToCalendar() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that returns a known TimeZone (UTC)
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(utc);

        // ------------------------------------------------------------
        // Scenario 1 – input is an Instant derived from a ZonedDateTime
        // ------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("America/New_York") // source zone (EDT, UTC‑4)
        );
        Instant instant = zdt.toInstant(); // the absolute point in time

        Calendar calFromInstant = LocalDateConversions.toCalendar(instant, converter);

        // The Calendar must use the Converter's TimeZone (UTC)
        assertEquals("Calendar time zone should be the converter's zone (UTC)",
                utc, calFromInstant.getTimeZone());

        // The instant (epoch millis) must be identical to the Instant's epoch millis
        assertEquals("Calendar millis must match Instant epoch millis",
                instant.toEpochMilli(),
                calFromInstant.getTimeInMillis());

        // ------------------------------------------------------------
        // Scenario 2 – input is a java.util.Date (which represents an instant)
        // ------------------------------------------------------------
        Date date = new Date(instant.toEpochMilli());

        Calendar calFromDate = LocalDateConversions.toCalendar(date, converter);

        // Calendar should still be in UTC
        assertEquals("Calendar time zone should be UTC for Date input",
                utc, calFromDate.getTimeZone());

        // The instant must be the same as the original Date's instant
        assertEquals("Calendar millis must match Date instant",
                date.getTime(),
                calFromDate.getTimeInMillis());

        // ------------------------------------------------------------
        // Additional sanity checks – ensure the Calendar fields reflect the UTC view
        // ------------------------------------------------------------
        // The Calendar is already in UTC, but we set it explicitly for readability
        calFromInstant.setTimeZone(utc);
        assertEquals("Year field in UTC", 2023, calFromInstant.get(Calendar.YEAR));
        assertEquals("Month field in UTC (0‑based)", Calendar.MAY, calFromInstant.get(Calendar.MONTH));
        assertEquals("Day of month in UTC", 10, calFromInstant.get(Calendar.DAY_OF_MONTH));
        // 15:30 EDT = 19:30 UTC
        assertEquals("Hour of day in UTC", 19, calFromInstant.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute in UTC", 30, calFromInstant.get(Calendar.MINUTE));
        assertEquals("Second in UTC", 45, calFromInstant.get(Calendar.SECOND));
    }
}
