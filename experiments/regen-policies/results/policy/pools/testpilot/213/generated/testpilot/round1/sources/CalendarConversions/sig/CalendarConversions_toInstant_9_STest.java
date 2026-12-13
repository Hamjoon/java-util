package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toInstant(Object, Converter)}.
 */
public class CalendarConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // Arrange: a known epoch millisecond value
        long epochMillis = 1_617_283_945_123L; // arbitrary fixed timestamp
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMillis);

        // A mock Converter – CalendarConversions should not invoke it for a Calendar instance
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to an Instant
        Instant result = CalendarConversions.toInstant(calendar, mockConverter);

        // Assert: the Instant matches the expected epoch millisecond value
        assertEquals("Instant should represent the same epoch milliseconds as the Calendar",
                     Instant.ofEpochMilli(epochMillis), result);

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
