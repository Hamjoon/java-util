package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a double value that represents seconds since the epoch
        double seconds = 12345.678;                     // 12 345.678 seconds
        long expectedMillis = (long) (seconds * 1000); // 12 345 678 ms

        // Use a known time‑zone so the result is deterministic
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Mock a Converter that returns an Options object whose getTimeZone() returns the UTC zone.
        // Deep stubs allow us to mock the chain converter.getOptions().getTimeZone()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(utc);

        // Act – invoke the method under test
        Calendar calendar = DoubleConversions.toCalendar(seconds, converter);

        // Assert – the calendar should be set to the expected epoch milliseconds
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("Calendar time zone must be the one supplied by the converter",
                utc, calendar.getTimeZone());
        assertEquals("Calendar should represent the correct instant",
                expectedMillis, calendar.getTimeInMillis());

        // The calendar should be cleared (no residual fields) except for the time we set.
        // After clear() and setTimeInMillis(), the fields YEAR, MONTH, DAY_OF_MONTH, etc.
        // are recomputed from the epoch value, so we simply verify that the fields are
        // consistent with the epoch millis.
        Calendar expected = Calendar.getInstance(utc);
        expected.clear();
        expected.setTimeInMillis(expectedMillis);
        assertThat(calendar, is(expected));
    }
}
