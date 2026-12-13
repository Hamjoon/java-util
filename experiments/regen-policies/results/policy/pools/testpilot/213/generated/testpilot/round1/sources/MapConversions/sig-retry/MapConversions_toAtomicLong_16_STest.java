package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_STest {

    @Test
    public void testToAtomicLong() {
        // 1. null input should return null (no conversion needed)
        assertNull(MapConversions.toAtomicLong(null, null));

        // 2. Passing an AtomicLong should return the same instance (identity)
        AtomicLong original = new AtomicLong(5L);
        assertSame("Should return the same AtomicLong instance", original,
                MapConversions.toAtomicLong(original, null));

        // 3. Numeric types should be converted to AtomicLong with the same long value
        assertEquals(10L, MapConversions.toAtomicLong(10, null).get());
        assertEquals(20L, MapConversions.toAtomicLong(20L, null).get());
        assertEquals(15L, MapConversions.toAtomicLong(15.9, null).get()); // truncates decimal part

        // 4. String containing a valid number should be parsed
        assertEquals(30L, MapConversions.toAtomicLong("30", null).get());

        // 5. Fallback conversion using a Converter when the type is not directly handled
        Converter mockConverter = Mockito.mock(Converter.class);
        Object custom = new Object();
        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(custom, Long.class)).thenReturn(40L);

        AtomicLong fromConverter = MapConversions.toAtomicLong(custom, mockConverter);
        assertNotNull("Converter fallback should produce a non‑null AtomicLong", fromConverter);
        assertEquals("Value should match the Long returned by the mock Converter", 40L, fromConverter.get());

        // Verify that the mock Converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
