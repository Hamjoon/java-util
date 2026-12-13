package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link DoubleConversions#toLocalTime(Object, Converter)}.
 *
 * The original test passed a {@code String} which caused a {@code ClassCastException}
 * because {@code DoubleConversions.toLocalTime} expects a {@code Double} (seconds since
 * midnight). This fixed version supplies a proper {@code Double} value and also
 * verifies that an existing {@code LocalTime} instance is returned unchanged.
 */
public class DoubleConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTimeFromDouble() {
        // A mock Converter is required by the method signature but is not used for the
        // conversion paths exercised in this test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a Double representing seconds since midnight (including fractional seconds)
        //    to LocalTime. 09:15:30.123 = 9*3600 + 15*60 + 30.123 = 33_330.123 seconds.
        Double doubleInput = 33_330.123;
        LocalTime expected = LocalTime.of(9, 15, 30, 123_000_000);
        LocalTime actual = DoubleConversions.toLocalTime(doubleInput, converter);
        assertEquals("Double conversion failed", expected, actual);
    }

    @Test
    public void testToLocalTimeWithExistingInstance() {
        Converter converter = Mockito.mock(Converter.class);

        // 2. Pass an existing LocalTime instance – the method should return the same instance.
        LocalTime original = LocalTime.of(23, 59, 59);
        LocalTime returned = DoubleConversions.toLocalTime(original, converter);
        assertSame("LocalTime instance should be returned unchanged", original, returned);
    }
}
