package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimestampConversions#toCalendar(Object, Converter)}.
 */
public class TimestampConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a known timestamp
        long epochMillis = 1_622_548_800_000L; // 2021-07-01T00:00:00Z
        Timestamp timestamp = new Timestamp(epochMillis);

        // Desired time zone for the conversion
        TimeZone expectedTimeZone = TimeZone.getTimeZone("UTC");

        // Mock a Converter that returns the expected time zone via its Options
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(expectedTimeZone);

        // Act: perform the conversion
        Calendar result = TimestampConversions.toCalendar(timestamp, converter);

        // Assert: the calendar reflects the timestamp's milliseconds
        assertEquals("Calendar time in millis should match the Timestamp", epochMillis, result.getTimeInMillis());

        // Assert: the calendar uses the time zone supplied by the Converter's Options
        assertEquals("Calendar time zone should be the one provided by the Converter", expectedTimeZone, result.getTimeZone());

        // Additional sanity check: the calendar is not null and is an instance of Calendar
        assertNotNull("Resulting Calendar should not be null", result);
        assertTrue("Result should be a Calendar instance", result instanceof Calendar);
    }
}
