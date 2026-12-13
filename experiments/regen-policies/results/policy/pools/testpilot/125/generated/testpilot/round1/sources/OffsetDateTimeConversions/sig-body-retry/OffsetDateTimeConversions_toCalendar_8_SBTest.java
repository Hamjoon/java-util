package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests the {@code OffsetDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toCalendar_8_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // The millisecond value we expect the calendar to hold.
        final long expectedMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z

        // Create a mock Converter and a mock Options that returns a known TimeZone.
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        TimeZone testTimeZone = TimeZone.getTimeZone("GMT+02:00");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(testTimeZone);

        // Act ----------------------------------------------------------------
        Calendar result = OffsetDateTimeConversions.toCalendar(expectedMillis, mockConverter);

        // Assert -------------------------------------------------------------
        assertNotNull("The returned Calendar should not be null", result);
        assertEquals("Calendar should use the TimeZone supplied by the Converter",
                     testTimeZone, result.getTimeZone());
        assertEquals("Calendar should contain the exact millisecond value supplied",
                     expectedMillis, result.getTimeInMillis());
    }
}
