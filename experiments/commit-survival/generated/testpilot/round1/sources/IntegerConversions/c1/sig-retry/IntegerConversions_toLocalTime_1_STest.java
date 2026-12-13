package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link IntegerConversions#toLocalTime(Object, Converter)}.
 */
public class IntegerConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // Create a mock Converter – the implementation of toLocalTime does not use it,
        // but the method signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // Null input should throw a NullPointerException (the method dereferences the argument).
        assertThrows(NullPointerException.class,
                () -> IntegerConversions.toLocalTime(null, converter));

        // Integer values are interpreted as seconds‑of‑day.
        LocalTime midnight = IntegerConversions.toLocalTime(0, converter);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        LocalTime oneHourOneMinuteOneSecond = IntegerConversions.toLocalTime(3661, converter);
        assertEquals(LocalTime.of(1, 1, 1), oneHourOneMinuteOneSecond);

        LocalTime lastSecondOfDay = IntegerConversions.toLocalTime(86_399, converter);
        assertEquals(LocalTime.of(23, 59, 59), lastSecondOfDay);

        // Long values should be handled the same way as Integer values.
        LocalTime longValue = IntegerConversions.toLocalTime(43_200L, converter); // 12:00:00
        assertEquals(LocalTime.NOON, longValue);
    }
}
