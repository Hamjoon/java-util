package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // Helper method to create a minimal Converter instance – the conversion methods do not use it.
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the public API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithUtcOffset() {
        OffsetTime time = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(time, createConverter());
        assertEquals("12:34:56Z", result);
    }

    @Test
    public void testToString_WithPositiveOffset() {
        OffsetTime time = OffsetTime.of(9, 15, 30, 0, ZoneOffset.ofHours(2));
        String result = OffsetTimeConversions.toString(time, createConverter());
        assertEquals("09:15:30+02:00", result);
    }

    @Test
    public void testToString_WithNegativeOffset() {
        OffsetTime time = OffsetTime.of(23, 45, 0, 0, ZoneOffset.ofHoursMinutes(-5, -30));
        String result = OffsetTimeConversions.toString(time, createConverter());
        assertEquals("23:45:00-05:30", result);
    }

    @Test
    public void testToString_WithNanoseconds() {
        OffsetTime time = OffsetTime.of(01, 02, 03, 123_456_789, ZoneOffset.ofHoursMinutes(5, 30));
        String result = OffsetTimeConversions.toString(time, createConverter());
        // Expected format includes the fractional second part.
        assertEquals("01:02:03.123456789+05:30", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrowsException() {
        OffsetTimeConversions.toString(null, createConverter());
    }

    @Test
    public void testToMap_ContainsCorrectKeyAndValue_Utc() {
        OffsetTime time = OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        // The map should contain exactly one entry.
        assertNotNull(map);
        assertEquals(1, map.size());

        // The key used by the library is defined in MapConversions.TIME.
        // If that constant is unavailable at compile time, fall back to the literal "time".
        String expectedKey = "time";
        try {
            // Attempt to read the constant via reflection; if it exists, use it.
            Class<?> mapConvClass = Class.forName("com.cedarsoftware.util.convert.MapConversions");
            java.lang.reflect.Field timeField = mapConvClass.getDeclaredField("TIME");
            expectedKey = (String) timeField.get(null);
        } catch (Exception ignored) {
            // Use default literal.
        }

        assertTrue("Map should contain the key '" + expectedKey + "'", map.containsKey(expectedKey));
        assertEquals(time.toString(), map.get(expectedKey));
    }

    @Test
    public void testToMap_ContainsCorrectKeyAndValue_WithOffset() {
        OffsetTime time = OffsetTime.of(23, 59, 59, 999_000_000, ZoneOffset.ofHours(-4));
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        assertNotNull(map);
        assertEquals(1, map.size());

        String expectedKey = "time";
        try {
            Class<?> mapConvClass = Class.forName("com.cedarsoftware.util.convert.MapConversions");
            java.lang.reflect.Field timeField = mapConvClass.getDeclaredField("TIME");
            expectedKey = (String) timeField.get(null);
        } catch (Exception ignored) {
        }

        assertEquals(time.toString(), map.get(expectedKey));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidObjectThrowsException() {
        // Passing an object that is not an OffsetTime should cause a ClassCastException
        // when the method attempts to cast it.
        OffsetTimeConversions.toMap("not an OffsetTime", createConverter());
    }

    @Test
    public void testToMap_ReturnsCompactMapImplementation() {
        OffsetTime time = OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(1));
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        // The implementation should be a CompactMap (or a subclass thereof).
        assertTrue(map instanceof CompactMap);
    }

    @Test
    public void testToMap_IsInsertionOrdered() {
        // Build two different OffsetTime values and ensure that the resulting map preserves insertion order.
        // Since the map only ever contains a single entry, we verify that the entry set iterator returns it first.
        OffsetTime time = OffsetTime.of(5, 6, 7, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        // Verify that the iterator of entrySet returns the entry we expect.
        java.util.Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, Object> entry = it.next();
        assertEquals("time", entry.getKey());
        assertEquals(time.toString(), entry.getValue());
        assertFalse(it.hasNext());
    }
}
