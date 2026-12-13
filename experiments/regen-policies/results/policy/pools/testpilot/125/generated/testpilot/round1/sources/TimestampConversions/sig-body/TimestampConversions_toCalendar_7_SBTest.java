package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the {@code TimestampConversions.toCalendar(Object, Converter)} method.
 */
public class TimestampConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a known timestamp and a converter that supplies a specific time‑zone.
        long expectedMillis = 1_617_283_945_123L; // arbitrary epoch millis
        Timestamp ts = new Timestamp(expectedMillis);

        // Mock a Converter whose Options return the desired TimeZone.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test.
        Calendar cal = TimestampConversions.toCalendar(ts, converter);

        // Assert: the calendar uses the supplied time‑zone and the correct instant.
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Calendar time zone should be the one supplied by the converter",
                utc, cal.getTimeZone());
        assertEquals("Calendar millis should match the Timestamp millis",
                expectedMillis, cal.getTimeInMillis());
    }
}
