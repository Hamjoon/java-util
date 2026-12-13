package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 */
public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct numeric conversion (no Converter needed)
        AtomicLong fromInt = NumberConversions.toAtomicLong(10, null);
        assertEquals("AtomicLong should contain the int value 10", 10L, fromInt.get());

        // 2. Conversion of a String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's toLong implementation eventually calls converter.convert(value, Long.class)
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        AtomicLong fromString = NumberConversions.toAtomicLong("123", mockConverter);
        assertEquals("AtomicLong should contain the converted long value 123", 123L, fromString.get());

        // Verify that the mock was actually used
        Mockito.verify(mockConverter).convert("123", Long.class);
    }
}
