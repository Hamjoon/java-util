package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the {@code LocalDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class LocalDateTimeConversions_toCalendar_11_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a known ZonedDateTime in UTC
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone

        // Mock the Converter and its Options to return the UTC time‑zone
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – invoke the method under test
        Calendar calendar = LocalDateTimeConversions.toCalendar(zonedDateTime, converter);

        // Assert – the Calendar should reflect the same instant and time‑zone
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("Time zone must be UTC",
                TimeZone.getTimeZone("UTC"), calendar.getTimeZone());

        long expectedMillis = zonedDateTime.toInstant().toEpochMilli();
        assertEquals("Calendar milliseconds must match ZonedDateTime instant",
                expectedMillis, calendar.getTimeInMillis());

        // Additional field checks for sanity
        assertEquals(2023, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.MAY, calendar.get(Calendar.MONTH)); // MONTH is zero‑based
        assertEquals(10, calendar.get(Calendar.DAY_OF_MONTH));
        assertEquals(15, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, calendar.get(Calendar.MINUTE));
        assertEquals(45, calendar.get(Calendar.SECOND));
    }
}
