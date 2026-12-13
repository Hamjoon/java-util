package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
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
        // Arrange ------------------------------------------------------------
        // Create a known ZonedDateTime instance.
        ZonedDateTime source = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45, 123_000_000,   // hour, minute, second, nanosecond
                ZoneId.of("America/New_York")
        );

        // Expected epoch‑millis for the source ZonedDateTime.
        long expectedMillis = source.toInstant().toEpochMilli();

        // Mock a Converter and its Options so that the converter reports a specific TimeZone.
        Converter converterMock = Mockito.mock(Converter.class);
        ConverterOptions optionsMock = Mockito.mock(ConverterOptions.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converterMock.getOptions()).thenReturn(optionsMock);
        Mockito.when(optionsMock.getTimeZone()).thenReturn(utc);

        // Act ----------------------------------------------------------------
        Calendar result = LocalDateTimeConversions.toCalendar(source, converterMock);

        // Assert -------------------------------------------------------------
        // The Calendar must use the TimeZone supplied by the Converter's Options.
        assertEquals("Calendar should use the UTC time zone from the converter options",
                utc, result.getTimeZone());

        // The Calendar's instant (millis since epoch) must match the source ZonedDateTime.
        assertEquals("Calendar milliseconds should match the source ZonedDateTime",
                expectedMillis, result.getTimeInMillis());

        // The Calendar should be a GregorianCalendar (the default from Calendar.getInstance()).
        assertTrue("Resulting Calendar should be an instance of GregorianCalendar",
                result instanceof java.util.GregorianCalendar);
    }
}
