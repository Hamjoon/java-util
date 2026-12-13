package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link IntegerConversions#toLocalTime(Object, Converter)}.
 */
public class IntegerConversions_toLocalTime_1_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known millisecond value and a mock Converter (not used by the conversion itself)
        Integer millis = 12_345; // 12 seconds and 345 milliseconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        LocalTime result = IntegerConversions.toLocalTime(millis, mockConverter);

        // Assert – the result should represent the same time‑of‑day as the millisecond value
        // Convert milliseconds to LocalTime: seconds = millis / 1000, nanos = (millis % 1000) * 1_000_000
        int seconds = millis / 1000;
        int nanos = (millis % 1000) * 1_000_000;
        LocalTime expected = LocalTime.ofSecondOfDay(seconds).plusNanos(nanos);
        assertEquals("LocalTime conversion from Integer milliseconds is incorrect", expected, result);

        // Additional assertion – passing a non‑Integer should result in a ClassCastException
        try {
            IntegerConversions.toLocalTime("not an integer", mockConverter);
            fail("Expected ClassCastException when input is not an Integer");
        } catch (ClassCastException e) {
            // Expected path
        }
    }
}
