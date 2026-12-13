package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toCalendar(Object, Converter)}.
 */
public class LocalTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a LocalTime with hour, minute, second and nanosecond components
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);

        // Mock a Converter that returns a non‑null ConverterOptions with a valid TimeZone
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act: convert the LocalTime to a Calendar
        Calendar cal = LocalTimeConversions.toCalendar(time, converter);

        // Assert: the Calendar reflects the time fields correctly
        assertNotNull("Calendar should not be null for a non‑null LocalTime", cal);
        assertEquals("Hour of day should match", 13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match", 45, cal.get(Calendar.MINUTE));
        assertEquals("Second should match", 30, cal.get(Calendar.SECOND));
        // Milliseconds are derived from nanoseconds (123_456_789 ns → 123 ms, truncating remainder)
        assertEquals("Millisecond should be derived from nanoseconds", 123, cal.get(Calendar.MILLISECOND));

        // The date part is expected to be the epoch (1970‑01‑01) when only a time is supplied
        assertEquals("Year should default to epoch year", 1970, cal.get(Calendar.YEAR));
        assertEquals("Month should default to January (0‑based)", Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals("Day of month should default to 1", 1, cal.get(Calendar.DAY_OF_MONTH));

        // Also verify that a null source returns null
        assertNull("Null source should result in null Calendar", LocalTimeConversions.toCalendar(null, converter));
    }
}
