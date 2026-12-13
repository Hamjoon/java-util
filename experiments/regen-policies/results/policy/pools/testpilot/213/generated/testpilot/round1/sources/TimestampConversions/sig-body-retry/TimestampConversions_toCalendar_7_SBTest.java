package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Options;          // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // Arrange – create a known Timestamp
        long expectedMillis = 1_617_283_945_123L; // arbitrary epoch millis
        Timestamp timestamp = new Timestamp(expectedMillis);

        // Arrange – mock a Converter that returns a specific TimeZone via its Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(utc);

        // Act – invoke the method under test
        Calendar result = TimestampConversions.toCalendar(timestamp, mockConverter);

        // Assert – the Calendar should contain the same instant and the expected TimeZone
        assertNotNull("Resulting Calendar must not be null", result);
        assertEquals("Calendar time (millis) must match Timestamp time",
                expectedMillis, result.getTimeInMillis());
        assertEquals("Calendar TimeZone must be the one supplied by the Converter",
                utc, result.getTimeZone());

        // Verify interaction with mocks
        Mockito.verify(mockConverter).getOptions();
        Mockito.verify(mockOptions).getTimeZone();
    }
}
