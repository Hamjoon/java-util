package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toAtomicLong(Object, Converter)}.
 */
public class MapConversions_toAtomicLong_16_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter – the implementation of toAtomicLong may call it,
        // but for the simple cases we test we only need it to handle String → Long conversion.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq("456"), Mockito.eq(Long.class)))
               .thenReturn(456L);

        // 1. Direct Number input – should be wrapped without using the converter.
        AtomicLong fromNumber = MapConversions.toAtomicLong(123L, converter);
        assertNotNull("AtomicLong should not be null for a numeric input", fromNumber);
        assertEquals("AtomicLong value should match the input number", 123L, fromNumber.get());

        // 2. String input – the method should rely on the converter to turn the String into a Long.
        AtomicLong fromString = MapConversions.toAtomicLong("456", converter);
        assertNotNull("AtomicLong should not be null for a String input", fromString);
        assertEquals("AtomicLong value should match the converted String value", 456L, fromString.get());

        // 3. Null input – the contract of toAtomicLong is to return null when the source is null.
        AtomicLong fromNull = MapConversions.toAtomicLong(null, converter);
        assertNull("AtomicLong should be null when the source object is null", fromNull);
    }
}
