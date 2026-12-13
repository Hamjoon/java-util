package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Options;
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

        // Mock the Options to return a specific TimeZone (UTC)
        Options options = mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(options.getTimeZone()).thenReturn(utc);

        // Mock the Converter to return the mocked Options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);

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
