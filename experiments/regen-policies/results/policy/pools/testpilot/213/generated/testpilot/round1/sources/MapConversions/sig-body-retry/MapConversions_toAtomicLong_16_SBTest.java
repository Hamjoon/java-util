package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct Number conversion
        AtomicLong fromNumber = MapConversions.toAtomicLong(123L, converter);
        assertNotNull("Conversion from Long should not be null", fromNumber);
        assertEquals("AtomicLong value should match the Long input", 123L, fromNumber.get());

        // 2. String conversion
        AtomicLong fromString = MapConversions.toAtomicLong("456", converter);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicLong value should match the numeric String input", 456L, fromString.get());

        // 3. Map with a 'value' key (the VALUE_KEYS constant used by MapConversions)
        Map<String, Object> map = new HashMap<>();
        map.put("value", "789");
        AtomicLong fromMap = MapConversions.toAtomicLong(map, converter);
        assertNotNull("Conversion from Map should not be null", fromMap);
        assertEquals("AtomicLong value should be taken from the map's 'value' entry", 789L, fromMap.get());

        // 4. Already an AtomicLong – should be returned unchanged (same instance)
        AtomicLong original = new AtomicLong(321L);
        AtomicLong fromAtomic = MapConversions.toAtomicLong(original, converter);
        assertSame("When the source is already an AtomicLong, the same instance should be returned", original, fromAtomic);

        // 5. Null input – should return null
        AtomicLong fromNull = MapConversions.toAtomicLong(null, converter);
        assertNull("Conversion from null should return null", fromNull);
    }
}
