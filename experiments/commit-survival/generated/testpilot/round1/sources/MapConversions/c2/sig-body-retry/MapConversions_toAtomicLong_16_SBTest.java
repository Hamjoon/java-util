package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_SBTest {

    /**
     * Tests {@link MapConversions#toAtomicLong(Object, Converter)} with several source types:
     * <ul>
     *   <li>A {@link Long} instance</li>
     *   <li>A numeric {@link String}</li>
     *   <li>A map containing a {@code "value"} entry</li>
     * </ul>
     * The test uses the standard {@link Converter} implementation (with default options). All three cases
     * should produce an {@link AtomicLong} whose value matches the original numeric content.
     */
    @Test
    public void testToAtomicLong() {
        // Use the real Converter with default options – it knows how to handle Long, String and Map cases.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct Long instance
        Object longSource = 123L;
        AtomicLong atomicFromLong = MapConversions.toAtomicLong(longSource, converter);
        assertNotNull("Result should not be null for Long source", atomicFromLong);
        assertEquals("AtomicLong value should match the Long source", 123L, atomicFromLong.get());

        // 2. Numeric String
        Object stringSource = "456";
        AtomicLong atomicFromString = MapConversions.toAtomicLong(stringSource, converter);
        assertNotNull("Result should not be null for String source", atomicFromString);
        assertEquals("AtomicLong value should match the numeric String source", 456L, atomicFromString.get());

        // 3. Map containing a "value" entry
        CompactLinkedMap mapSource = new CompactLinkedMap();
        mapSource.put("value", 789L);
        AtomicLong atomicFromMap = MapConversions.toAtomicLong(mapSource, converter);
        assertNotNull("Result should not be null for Map source", atomicFromMap);
        assertEquals("AtomicLong value should match the map's 'value' entry", 789L, atomicFromMap.get());
    }
}
