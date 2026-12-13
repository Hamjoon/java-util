package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test passed raw values (Long, String) directly to {@code toAtomicLong},
 * but the implementation expects a {@code Map} (typically a map produced by the
 * conversion framework) that contains the value under a well‑known key (by default
 * {@code "value"}).  Supplying a plain {@code Long} caused a {@code ClassCastException}
 * when the method attempted to cast the source to {@code Map}.  This fixed test
 * supplies the appropriate map structure.
 */
public class MapConversions_toAtomicLong_16_STest {

    @Test
    public void testToAtomicLong() {
        // Mock Converter – only needed for the String → Long conversion path.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq("456"), Mockito.eq(Long.class)))
               .thenReturn(456L);

        // 1. Direct Number input wrapped in a map – should be converted without using the converter.
        Map<String, Object> numberMap = new HashMap<>();
        numberMap.put("value", 123L);
        AtomicLong fromNumber = MapConversions.toAtomicLong(numberMap, converter);
        assertNotNull("AtomicLong should not be null for a numeric input", fromNumber);
        assertEquals("AtomicLong value should match the input number", 123L, fromNumber.get());

        // 2. String input wrapped in a map – the method should rely on the converter
        //    to turn the String into a Long.
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("value", "456");
        AtomicLong fromString = MapConversions.toAtomicLong(stringMap, converter);
        assertNotNull("AtomicLong should not be null for a String input", fromString);
        assertEquals("AtomicLong value should match the converted String value", 456L, fromString.get());

        // 3. Null input – the contract of toAtomicLong is to return null when the source is null.
        AtomicLong fromNull = MapConversions.toAtomicLong(null, converter);
        assertNull("AtomicLong should be null when the source object is null", fromNull);
    }
}
