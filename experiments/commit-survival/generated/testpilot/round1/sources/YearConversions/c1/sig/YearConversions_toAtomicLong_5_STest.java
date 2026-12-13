package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicLong(Object, Converter)}.
 */
public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter that knows how to turn a String into a Long.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("2022", Long.class)).thenReturn(2022L);

        // 1. Convert a String representation of a year.
        AtomicLong fromString = YearConversions.toAtomicLong("2022", converter);
        assertNotNull("Result should not be null for a valid String", fromString);
        assertEquals("AtomicLong should contain the parsed long value", 2022L, fromString.get());
        // Verify that the mock converter was used for the String case.
        Mockito.verify(converter).convert("2022", Long.class);

        // 2. Convert a Number (Integer) directly – the method should handle Numbers without delegating to the Converter.
        AtomicLong fromInteger = YearConversions.toAtomicLong(Integer.valueOf(1999), converter);
        assertNotNull("Result should not be null for a valid Integer", fromInteger);
        assertEquals("AtomicLong should contain the integer value as long", 1999L, fromInteger.get());

        // Ensure no further interactions with the mock after the Integer case.
        Mockito.verifyNoMoreInteractions(converter);

        // 3. Null input should result in null output (no conversion attempted).
        assertNull("Result should be null when the source object is null",
                YearConversions.toAtomicLong(null, converter));
    }
}
