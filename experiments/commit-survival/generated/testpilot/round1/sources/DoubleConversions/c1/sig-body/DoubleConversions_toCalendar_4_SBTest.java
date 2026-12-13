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
        // Arrange: a known epoch expressed in seconds (including a fractional part)
        double seconds = 1_234_567.890;                     // 1,234,567.890 seconds since epoch
        long expectedMillis = (long) (seconds * 1_000L);    // expected milliseconds

        // Use a deterministic time‑zone so the Calendar instance is predictable
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Mock the ConverterOptions (or whatever type the real Converter returns)
        // The concrete type is not important for the test – we only need getTimeZone().
        class OptionsStub {
            TimeZone getTimeZone() { return utc; }
        }
        OptionsStub optionsStub = new OptionsStub();

        // Mock the Converter to return our stubbed options
        Converter converterMock = Mockito.mock(Converter.class);
        Mockito.when(converterMock.getOptions()).thenReturn(optionsStub);

        // Act: invoke the method under test
        Calendar result = DoubleConversions.toCalendar(seconds, converterMock);

        // Assert: the Calendar has the correct time‑zone and epoch milliseconds
        assertEquals("Calendar should use the supplied UTC time‑zone", utc, result.getTimeZone());
        assertEquals("Calendar should represent the correct epoch milliseconds",
                     expectedMillis, result.getTimeInMillis());
    }
}
