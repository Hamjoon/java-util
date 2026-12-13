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
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123

        // Mock a Converter that returns a non‑null ConverterOptions with a valid TimeZone.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());

        // Act: convert the LocalTime to a Calendar
        Calendar calendar = LocalTimeConversions.toCalendar(localTime, mockConverter);

        // Assert: the Calendar is not null and contains the expected time fields
        assertNotNull("Resulting Calendar should not be null", calendar);
        assertEquals("Hour of day should match LocalTime hour", 13, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match LocalTime minute", 45, calendar.get(Calendar.MINUTE));
        assertEquals("Second should match LocalTime second", 30, calendar.get(Calendar.SECOND));
        assertEquals("Millisecond should match LocalTime nanosecond fraction", 123, calendar.get(Calendar.MILLISECOND));
    }
}
