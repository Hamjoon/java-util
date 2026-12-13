package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 */
public class DurationConversions_toAtomicLong_3_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert a java.time.Duration (5 seconds) → AtomicLong representing milliseconds.
        Duration duration = Duration.ofSeconds(5);
        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertNotNull("Result should not be null for Duration input", result);
        assertEquals("Duration of 5 seconds should become 5000 milliseconds", 5_000L, result.get());

        // 2. Convert a Number (Integer) using a mocked Converter.
        // The Converter is expected to turn the Integer 42 into a Long 42L.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(42, Long.class)).thenReturn(42L);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        result = DurationConversions.toAtomicLong(42, mockConverter);
        assertNotNull("Result should not be null for Number input with mock Converter", result);
        assertEquals("Integer 42 should be converted to AtomicLong 42", 42L, result.get());

        // 3. Convert a String using the same mocked Converter.
        // The Converter is expected to turn the String \"123\" into a Long 123L.
        result = DurationConversions.toAtomicLong("123", mockConverter);
        assertNotNull("Result should not be null for String input with mock Converter", result);
        assertEquals("String \"123\" should be converted to AtomicLong 123", 123L, result.get());

        // Verify that the mock was used exactly once for each conversion.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(42, Long.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Long.class);
    }
}
