package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class NumberConversions_toAtomicLong_17_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null source should throw NPE (current implementation does not handle null gracefully)
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toAtomicLong(null, null));

        // 2. Direct Number conversion (Long)
        AtomicLong fromLong = NumberConversions.toAtomicLong(Long.valueOf(123L), null);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Converted value should match the original long", 123L, fromLong.get());

        // 3. String numeric conversion
        AtomicLong fromString = NumberConversions.toAtomicLong("456", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("Converted value should match the numeric string", 456L, fromString.get());

        // 4. Already an AtomicLong – should be returned unchanged
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = NumberConversions.toAtomicLong(original, null);
        assertSame("AtomicLong instance should be returned unchanged", original, fromAtomic);

        // 5. Fallback to a custom Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(999L);
        // Assume the Converter API: <T> T convert(Object from, Class<T> to);
        Mockito.when(mockConverter.convert(unknown, AtomicLong.class)).thenReturn(expected);

        AtomicLong fromConverter = NumberConversions.toAtomicLong(unknown, mockConverter);
        assertNotNull("Result from custom converter must not be null", fromConverter);
        assertEquals("Value should be supplied by the mock converter", 999L, fromConverter.get());

        // Verify that the mock converter was actually invoked
        Mockito.verify(mockConverter).convert(unknown, AtomicLong.class);
    }
}
