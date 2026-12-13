package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampConversions#toCalendar(Object, Converter)}.
 */
public class TimestampConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a known timestamp value
        long expectedMillis = 1_622_548_800_123L; // arbitrary epoch millis
        Timestamp timestamp = new Timestamp(expectedMillis);

        // Mock a Converter that returns a specific TimeZone via its Options
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone expectedTimeZone = TimeZone.getTimeZone("America/Los_Angeles");
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(expectedTimeZone);

        // Act: invoke the method under test
        Calendar result = TimestampConversions.toCalendar(timestamp, converter);

        // Assert: the Calendar reflects the timestamp's millis and the supplied TimeZone
        assertEquals("Calendar should contain the same millis as the Timestamp",
                     expectedMillis, result.getTimeInMillis());
        assertSame("Calendar should use the TimeZone supplied by the Converter",
                   expectedTimeZone, result.getTimeZone());
    }
}
