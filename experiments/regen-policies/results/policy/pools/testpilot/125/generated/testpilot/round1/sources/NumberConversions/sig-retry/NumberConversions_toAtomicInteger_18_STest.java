package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

public class NumberConversions_toAtomicInteger_18_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Null input should return null (no conversion needed)
        // Provide a mock Converter that safely returns null for a null source value.
        Converter nullSafeConverter = Mockito.mock(Converter.class);
        Mockito.when(nullSafeConverter.convert(Mockito.isNull(), Mockito.eq(AtomicInteger.class)))
               .thenReturn(null);
        assertNull(NumberConversions.toAtomicInteger(null, nullSafeConverter));

        // 2. Input already an AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(10);
        assertSame(original, NumberConversions.toAtomicInteger(original, null));

        // 3. Integer input should be converted to a new AtomicInteger with the same int value
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(Integer.valueOf(5), null);
        assertNotNull(fromInt);
        assertEquals(5, fromInt.get());

        // 4. Long input should be converted using its intValue()
        AtomicInteger fromLong = NumberConversions.toAtomicInteger(Long.valueOf(12L), null);
        assertNotNull(fromLong);
        assertEquals(12, fromLong.get());

        // 5. String input should be parsed as an integer
        AtomicInteger fromString = NumberConversions.toAtomicInteger("42", null);
        assertNotNull(fromString);
        assertEquals(42, fromString.get());

        // 6. For an unsupported type the method should delegate to the provided Converter
        Object custom = new Object();
        AtomicInteger expected = new AtomicInteger(99);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger result = NumberConversions.toAtomicInteger(custom, mockConverter);
        assertSame(expected, result);
        Mockito.verify(mockConverter).convert(custom, AtomicInteger.class);
    }
}
