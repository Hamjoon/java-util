package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a LocalTime with hour, minute, second and nanosecond precision
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);

        // Mock a Converter that returns a specific TimeZone (UTC) via its Options
        Converter converter = mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(converter.getOptions().getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test
        Calendar result = LocalTimeConversions.toCalendar(localTime, converter);

        // Assert: basic sanity checks
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should use the UTC time zone supplied by the converter",
                utc, result.getTimeZone());

        // Verify that hour, minute, second and millisecond are correctly transferred
        assertEquals("Hour of day should match LocalTime hour", 13, result.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match LocalTime minute", 45, result.get(Calendar.MINUTE));
        assertEquals("Second should match LocalTime second", 30, result.get(Calendar.SECOND));
        // Nanoseconds -> milliseconds (123_456_789 ns = 123 ms)
        assertEquals("Millisecond should be derived from LocalTime nanosecond value", 123,
                result.get(Calendar.MILLISECOND));

        // Verify that the date part of the Calendar corresponds to "today" in UTC
        Calendar nowUtc = Calendar.getInstance(utc);
        assertEquals("Year should be today's year in UTC", nowUtc.get(Calendar.YEAR), result.get(Calendar.YEAR));
        assertEquals("Month should be today's month in UTC", nowUtc.get(Calendar.MONTH), result.get(Calendar.MONTH));
        assertEquals("Day of month should be today's day in UTC", nowUtc.get(Calendar.DAY_OF_MONTH), result.get(Calendar.DAY_OF_MONTH));
    }
}
