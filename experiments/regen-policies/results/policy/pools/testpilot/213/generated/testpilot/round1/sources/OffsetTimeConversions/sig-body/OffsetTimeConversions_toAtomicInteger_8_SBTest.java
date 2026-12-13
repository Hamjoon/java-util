package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toAtomicInteger(Object, Converter)}.
 */
public class OffsetTimeConversions_toAtomicInteger_8_SBTest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct numeric conversion (Integer)
        Converter dummyConverter1 = Mockito.mock(Converter.class);
        AtomicInteger result1 = OffsetTimeConversions.toAtomicInteger(5, dummyConverter1);
        assertEquals("AtomicInteger should contain the int value of the Integer input", 5, result1.get());

        // 2. Direct numeric conversion (String)
        Converter dummyConverter2 = Mockito.mock(Converter.class);
        AtomicInteger result2 = OffsetTimeConversions.toAtomicInteger("123", dummyConverter2);
        assertEquals("AtomicInteger should contain the int value parsed from the String input", 123, result2.get());

        // 3. Conversion via a custom Converter for a non‑standard type
        class CustomType {}
        CustomType custom = new CustomType();

        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter contract in Cedar's library is: Object convert(Object from, Class<?> toClass)
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Long.class))).thenReturn(99L);

        AtomicInteger result3 = OffsetTimeConversions.toAtomicInteger(custom, mockConverter);
        assertEquals("AtomicInteger should contain the int value returned by the mocked Converter", 99, result3.get());
    }
}
