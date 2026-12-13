package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toAtomicInteger_15_STest {

    @Test
    public void testToAtomicInteger() {
        // Mock Converter – used only for the fallback path
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull(MapConversions.toAtomicInteger(null, converter));

        // 2. Input already an AtomicInteger – should be returned unchanged
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger same = MapConversions.toAtomicInteger(original, converter);
        assertSame("AtomicInteger instance should be returned unchanged", original, same);

        // 3. Numeric types – should be converted to a new AtomicInteger with the same int value
        AtomicInteger fromInt = MapConversions.toAtomicInteger(Integer.valueOf(5), converter);
        assertEquals("Integer value should be converted correctly", 5, fromInt.get());

        AtomicInteger fromLong = MapConversions.toAtomicInteger(Long.valueOf(123L), converter);
        assertEquals("Long value should be converted correctly", 123, fromLong.get());

        // 4. String containing a number – should be parsed
        AtomicInteger fromString = MapConversions.toAtomicInteger("99", converter);
        assertEquals("String numeric value should be parsed correctly", 99, fromString.get());

        // 5. Fallback to Converter for an unsupported type
        Object custom = new Object();
        AtomicInteger delegated = new AtomicInteger(42);
        Mockito.when(converter.convert(custom, AtomicInteger.class)).thenReturn(delegated);

        AtomicInteger fromCustom = MapConversions.toAtomicInteger(custom, converter);
        assertSame("Converter result should be returned for unsupported types", delegated, fromCustom);
        Mockito.verify(converter).convert(custom, AtomicInteger.class);
    }
}
