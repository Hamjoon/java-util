package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // Helper to create a minimal, functional Converter (its behaviour is irrelevant for the static methods)
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that toString returns the ISO‑8601 representation of the supplied OffsetTime.
     */
    @Test
    public void testToStringTypical() {
        Converter converter = createConverter();
        OffsetTime now = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        String expected = now.format(DateTimeFormatter.ISO_OFFSET_TIME);
        String actual = OffsetTimeConversions.toString(now, converter);
        assertEquals("ISO formatted string should match", expected, actual);
    }

    /**
     * Verify that toString works with the extreme values OffsetTime.MIN and OffsetTime.MAX.
     */
    @Test
    public void testToStringEdgeValues() {
        Converter converter = createConverter();

        // MIN (00:00:00.000000000-18:00)
        String minExpected = OffsetTime.MIN.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals(minExpected, OffsetTimeConversions.toString(OffsetTime.MIN, converter));

        // MAX (23:59:59.999999999+18:00)
        String maxExpected = OffsetTime.MAX.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals(maxExpected, OffsetTimeConversions.toString(OffsetTime.MAX, converter));
    }

    /**
     * Passing {@code null} as the source object should result in a NullPointerException
     * because the method casts the argument without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringNullArgument() {
        Converter converter = createConverter();
        OffsetTimeConversions.toString(null, converter);
    }

    /**
     * Passing an object that is not an {@code OffsetTime} should cause a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToStringWrongType() {
        Converter converter = createConverter();
        OffsetTimeConversions.toString("not an offset time", converter);
    }

    /**
     * Verify that toMap returns a map containing a single entry with the key defined in
     * {@link MapConversions#TIME} and the value equal to {@code OffsetTime#toString()}.
     */
    @Test
    public void testToMapTypical() {
        Converter converter = createConverter();
        OffsetTime sample = OffsetTime.of(9, 15, 0, 0, ZoneOffset.UTC);
        Map<String, Object> result = OffsetTimeConversions.toMap(sample, converter);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key is defined by MapConversions.TIME
        String key = MapConversions.TIME;
        assertTrue("Map must contain the TIME key", result.containsKey(key));
        assertEquals("Map value must be the OffsetTime string representation",
                sample.toString(), result.get(key));
    }

    /**
     * Verify that toMap works with the extreme OffsetTime values.
     */
    @Test
    public void testToMapEdgeValues() {
        Converter converter = createConverter();

        Map<String, Object> minMap = OffsetTimeConversions.toMap(OffsetTime.MIN, converter);
        assertEquals(OffsetTime.MIN.toString(), minMap.get(MapConversions.TIME));

        Map<String, Object> maxMap = OffsetTimeConversions.toMap(OffsetTime.MAX, converter);
        assertEquals(OffsetTime.MAX.toString(), maxMap.get(MapConversions.TIME));
    }

    /**
     * Passing {@code null} to toMap should raise a NullPointerException (the cast fails).
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullArgument() {
        Converter converter = createConverter();
        OffsetTimeConversions.toMap(null, converter);
    }

    /**
     * Passing a wrong type to toMap should raise a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        Converter converter = createConverter();
        OffsetTimeConversions.toMap(12345, converter);
    }

    /**
     * Ensure that the map implementation returned is a CompactMap and respects insertion order.
     * The builder used in OffsetTimeConversions creates an insertion‑ordered CompactMap.
     */
    @Test
    public void testToMapReturnsInsertionOrderedCompactMap() {
        Converter converter = createConverter();
        OffsetTime time = OffsetTime.of(1, 2, 3, 0, ZoneOffset.ofHours(5));
        Map<String, Object> map = OffsetTimeConversions.toMap(time, converter);

        // The concrete class should be CompactMap (or a subclass thereof)
        assertTrue("Returned map should be an instance of CompactMap",
                map instanceof CompactMap);

        // Insertion order: only one entry, but we can still verify that iteration order matches key set order
        String firstKey = map.keySet().iterator().next();
        assertEquals("The only key must be MapConversions.TIME", MapConversions.TIME, firstKey);
    }
}
