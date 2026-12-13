package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // Helper to create a Converter instance – the conversion methods ignore it, but the signature requires it.
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library; if not, use null (the methods don’t use it).
        try {
            return new Converter(new ConverterOptions());
        } catch (Throwable t) {
            // Fallback – the methods never touch the converter, so returning null is safe.
            return null;
        }
    }

    @Test
    public void testToString_WithPositiveOffset() {
        OffsetTime ot = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHoursMinutes(2, 30));
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        assertEquals("12:34:56+02:30", result);
    }

    @Test
    public void testToString_WithNegativeOffset() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.ofHours(-5));
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        // ISO_OFFSET_TIME prints the fraction without trailing zeros; the expected string includes the nanos.
        assertEquals("23:59:59.123456789-05:00", result);
    }

    @Test
    public void testToString_WithZeroOffset() {
        OffsetTime ot = OffsetTime.of(08, 15, 30, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        assertEquals("08:15:30Z", result);
    }

    @Test
    public void testToString_WithNanosecondsAndZeroOffset() {
        OffsetTime ot = OffsetTime.of(01, 02, 03, 1_000_000, ZoneOffset.UTC); // 1 millisecond
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        assertEquals("01:02:03.001Z", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrowsNPE() {
        // The method casts the object to OffsetTime and then calls format – a null argument will cause NPE.
        OffsetTimeConversions.toString(null, dummyConverter());
    }

    @Test
    public void testToMap_ReturnsCompactLinkedMapWithCorrectEntry() {
        OffsetTime ot = OffsetTime.of(14, 0, 0, 0, ZoneOffset.ofHours(1));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, dummyConverter());

        // Verify the concrete map type
        assertTrue("Map should be a CompactLinkedMap", map instanceof CompactLinkedMap);

        // Verify exactly one entry
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // Verify the key is the constant from MapConversions
        assertTrue("Map should contain the TIME key", map.containsKey(MapConversions.TIME));

        // Verify the value matches OffsetTime.toString()
        assertEquals("Map value should be the string representation of the OffsetTime",
                ot.toString(),
                map.get(MapConversions.TIME));
    }

    @Test
    public void testToMap_WithDifferentOffsetProducesCorrespondingString() {
        OffsetTime ot = OffsetTime.of(23, 45, 12, 987_654_321, ZoneOffset.ofHoursMinutes(-3, -45));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, dummyConverter());

        assertEquals("-03:45", ((String) map.get(MapConversions.TIME)).substring(8)); // offset part
        assertEquals(ot.toString(), map.get(MapConversions.TIME));
    }
}
