package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLong(Object, Converter)}.
 */
public class NumberConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // Create a mock Converter – it will only be used for a type that NumberConversions
        // cannot handle directly.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct numeric conversions – the method should return the primitive long value
        //    without delegating to the Converter.
        assertEquals(42L, NumberConversions.toLong(42L, converter));
        assertEquals(7L, NumberConversions.toLong(7, converter));
        assertEquals(3L, NumberConversions.toLong((short) 3, converter));
        assertEquals(9L, NumberConversions.toLong((byte) 9, converter));
        assertEquals(1234567890123L, NumberConversions.toLong(1234567890123L, converter));

        // 2. String conversion – a numeric string should be parsed to a long.
        assertEquals(123L, NumberConversions.toLong("123", converter));
        assertEquals(-456L, NumberConversions.toLong("-456", converter));

        // 3. Null handling – the contract of NumberConversions is to return 0L for null.
        assertEquals(0L, NumberConversions.toLong(null, converter));

        // 4. Fallback to the supplied Converter for an unsupported type.
        Object custom = new Object();
        Mockito.when(converter.convert(custom, Long.class)).thenReturn(999L);
        assertEquals(999L, NumberConversions.toLong(custom, converter));
        Mockito.verify(converter, Mockito.times(1)).convert(custom, Long.class);

        // Verify that the mock was not used for any of the earlier cases.
        Mockito.verifyNoMoreInteractions(converter);
    }
}
