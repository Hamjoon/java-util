package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a LocalTime with a known nanosecond value
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789); // 123 ms + 456 µs + 789 ns

        // Ensure the default TimeZone is UTC so that the Calendar created by the method uses UTC.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);

        // Mock the Converter – we do not need any Options object for this test.
        Converter converter = mock(Converter.class);
        // The implementation of LocalTimeConversions.toCalendar checks converter.getOptions()
        // but can handle a null return, so we simply return null here.
        when(converter.getOptions()).thenReturn(null);

        // Act: invoke the method under test
        Calendar cal = LocalTimeConversions.toCalendar(time, converter);

        // Assert: verify the Calendar fields are set correctly
        assertNotNull("Calendar should not be null", cal);
        assertEquals("TimeZone should be UTC", utc, cal.getTimeZone());
        assertEquals("Hour of day should match", 13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match", 45, cal.get(Calendar.MINUTE));
        assertEquals("Second should match", 30, cal.get(Calendar.SECOND));
        // Nano -> milli conversion (123_456_789 ns = 123 ms)
        assertEquals("Millisecond should be derived from nanoseconds", 123, cal.get(Calendar.MILLISECOND));
    }
}
