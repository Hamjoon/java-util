package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link DoubleConversions#toLocalTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // A mock Converter is required by the method signature but is not used for the
        // conversion paths exercised in this test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a well‑formed ISO‑8601 time string (with fractional seconds) to LocalTime.
        Object stringInput = "09:15:30.123";
        LocalTime expectedFromString = LocalTime.of(9, 15, 30, 123_000_000);
        LocalTime actualFromString = DoubleConversions.toLocalTime(stringInput, converter);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Pass an existing LocalTime instance – the method should return the same instance.
        LocalTime original = LocalTime.of(23, 59, 59);
        LocalTime returned = DoubleConversions.toLocalTime(original, converter);
        assertSame("LocalTime instance should be returned unchanged", original, returned);
    }
}
