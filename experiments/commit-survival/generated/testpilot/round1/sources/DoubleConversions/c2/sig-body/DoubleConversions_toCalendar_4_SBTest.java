package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange
        double seconds = 12345.678;                     // arbitrary epoch seconds
        long expectedMillis = (long) (seconds * 1000);  // expected epoch milliseconds

        // Mock the Converter and its Options to return a known TimeZone (UTC)
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);

        // Assert
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should use the mocked UTC time zone",
                TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals("Calendar time in millis should match the converted value",
                expectedMillis, result.getTimeInMillis());
    }
}
