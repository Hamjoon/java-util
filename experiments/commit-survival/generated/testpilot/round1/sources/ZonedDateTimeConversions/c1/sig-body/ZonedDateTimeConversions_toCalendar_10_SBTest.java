package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the {@code ZonedDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class ZonedDateTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45, 123_000_000,   // hour, minute, second, nanosecond
                ZoneId.of("UTC"));         // zone

        // Mock the Options to return a specific TimeZone (America/New_York)
        Options mockOptions = Mockito.mock(Options.class);
        TimeZone nyTimeZone = TimeZone.getTimeZone("America/New_York");
        Mockito.when(mockOptions.getTimeZone()).thenReturn(nyTimeZone);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        Calendar result = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);

        // Assert – the Calendar uses the supplied TimeZone
        assertEquals("Calendar should use the TimeZone supplied by the Converter",
                nyTimeZone, result.getTimeZone());

        // Assert – the instant (millis since epoch) matches the ZonedDateTime's instant
        long expectedMillis = zdt.toInstant().toEpochMilli();
        assertEquals("Calendar time in millis must match ZonedDateTime instant",
                expectedMillis, result.getTimeInMillis());

        // Additional sanity check: the fields of the Calendar correspond to the same instant
        // when interpreted in the New York time zone.
        Calendar expectedCal = Calendar.getInstance(nyTimeZone);
        expectedCal.setTimeInMillis(expectedMillis);
        assertEquals("Year field should match", expectedCal.get(Calendar.YEAR), result.get(Calendar.YEAR));
        assertEquals("Month field should match", expectedCal.get(Calendar.MONTH), result.get(Calendar.MONTH));
        assertEquals("Day of month should match", expectedCal.get(Calendar.DAY_OF_MONTH), result.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day should match", expectedCal.get(Calendar.HOUR_OF_DAY), result.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match", expectedCal.get(Calendar.MINUTE), result.get(Calendar.MINUTE));
        assertEquals("Second should match", expectedCal.get(Calendar.SECOND), result.get(Calendar.SECOND));
        assertEquals("Millisecond should match", expectedCal.get(Calendar.MILLISECOND), result.get(Calendar.MILLISECOND));
    }
}
