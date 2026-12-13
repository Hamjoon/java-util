package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a Double representing seconds (including fractional part) since midnight.
        // 3661.5 seconds = 1 hour, 1 minute, 1.5 seconds.
        Double secondsSinceMidnight = 3661.5;
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method for Double input

        // Act
        LocalTime result = DoubleConversions.toLocalTime(secondsSinceMidnight, mockConverter);

        // Assert – verify that the conversion yields the expected LocalTime.
        // Expected: 01:01:01.500 (hour, minute, second, nanosecond)
        LocalTime expected = LocalTime.of(1, 1, 1, 500_000_000);
        assertEquals("The converted LocalTime does not match the expected value.", expected, result);

        // Additional sanity checks
        assertEquals(1, result.getHour());
        assertEquals(1, result.getMinute());
        assertEquals(1, result.getSecond());
        assertEquals(500_000_000, result.getNano());
    }
}
