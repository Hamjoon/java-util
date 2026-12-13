package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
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
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateConversions_toCalendar_9_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));
        long expectedMillis = source.toInstant().toEpochMilli();

        // Mock the Converter hierarchy to return a UTC TimeZone via Options
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – invoke the method under test
        Calendar result = LocalDateConversions.toCalendar(source, converter);

        // Assert – Calendar reflects the same instant and the supplied TimeZone
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time zone must be UTC", TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals("Calendar epoch millis must match source", expectedMillis, result.getTimeInMillis());

        // Additional sanity checks on individual fields
        assertEquals("Year field mismatch", 2023, result.get(Calendar.YEAR));
        assertEquals("Month field mismatch (0‑based)", Calendar.MAY, result.get(Calendar.MONTH));
        assertEquals("Day of month mismatch", 10, result.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day mismatch", 15, result.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute mismatch", 30, result.get(Calendar.MINUTE));
        assertEquals("Second mismatch", 45, result.get(Calendar.SECOND));
        assertEquals("Millisecond mismatch", 123, result.get(Calendar.MILLISECOND));
    }
}
