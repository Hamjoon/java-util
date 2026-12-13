package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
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
        // Scenario 1 – input is a ZonedDateTime with a non‑UTC zone
        // ------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("America/New_York") // source zone
        );

        Calendar calFromZdt = LocalDateConversions.toCalendar(zdt, converter);

        // The Calendar must use the Converter's TimeZone (UTC)
        assertEquals("Calendar time zone should be the converter's zone (UTC)",
                utc, calFromZdt.getTimeZone());

        // The instant (epoch millis) must be identical to the ZonedDateTime's instant
        assertEquals("Calendar millis must match ZonedDateTime instant",
                zdt.toInstant().toEpochMilli(),
                calFromZdt.getTimeInMillis());

        // ------------------------------------------------------------
        // Scenario 2 – input is a java.util.Date (which represents an instant)
        // ------------------------------------------------------------
        Date date = new Date(zdt.toInstant().toEpochMilli());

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
        calFromZdt.setTimeZone(utc); // already UTC, but explicit for clarity
        assertEquals("Year field in UTC", 2023, calFromZdt.get(Calendar.YEAR));
        assertEquals("Month field in UTC (0‑based)", Calendar.MAY, calFromZdt.get(Calendar.MONTH));
        assertEquals("Day of month in UTC", 10, calFromZdt.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day in UTC", 19, calFromZdt.get(Calendar.HOUR_OF_DAY)); // 15:30 EDT = 19:30 UTC
        assertEquals("Minute in UTC", 30, calFromZdt.get(Calendar.MINUTE));
        assertEquals("Second in UTC", 45, calFromZdt.get(Calendar.SECOND));
    }
}
