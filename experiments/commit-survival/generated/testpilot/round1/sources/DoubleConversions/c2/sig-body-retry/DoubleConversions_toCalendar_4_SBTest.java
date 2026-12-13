package com.cedarsoftware.util.convert;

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

        // Create a mock Converter that returns a known TimeZone (UTC) via deep stubs
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getTimeZone())
               .thenReturn(TimeZone.getTimeZone("UTC"));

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
