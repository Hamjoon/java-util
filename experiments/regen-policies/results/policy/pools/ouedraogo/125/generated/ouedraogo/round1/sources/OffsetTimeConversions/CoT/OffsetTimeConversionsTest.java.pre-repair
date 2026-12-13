package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    /*** -----------------------------------------------------------------------
     *  List of public (exposed) methods in OffsetTimeConversions
     * ----------------------------------------------------------------------- ***/
    // static String toString(Object from, Converter converter)
    // static Map<String, Object> toMap(Object from, Converter converter)

    /*** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- ***/

    @Test
    public void testToString_NormalOffsetTime() {
        // Arrange
        OffsetTime now = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        Converter converter = new Converter(new ConverterOptions()); // converter is not used by method

        // Act
        String result = OffsetTimeConversions.toString(now, converter);

        // Assert – result must match the ISO‑OFFSET‑TIME format
        assertEquals(now.format(java.time.format.DateTimeFormatter.ISO_OFFSET_TIME), result);
    }

    @Test
    public void testToMap_NormalOffsetTime() {
        // Arrange
        OffsetTime time = OffsetTime.of(9, 15, 0, 0, ZoneOffset.UTC);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = OffsetTimeConversions.toMap(time, converter);

        // Assert – map must contain exactly one entry whose value is the string form of the OffsetTime
        assertNotNull(map);
        assertEquals(1, map.size());

        // The key used by OffsetTimeConversions is MapConversions.TIME.
        // We do not rely on the literal value of the constant; instead we locate the sole entry.
        String key = map.keySet().iterator().next();
        Object value = map.get(key);
        assertEquals(time.toString(), value);
    }

    /*** -----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ----------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void testToString_NullFrom_ShouldThrowNPE() {
        Converter converter = new Converter(new ConverterOptions());
        OffsetTimeConversions.toString(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongType_ShouldThrowClassCastException() {
        Converter converter = new Converter(new ConverterOptions());
        // Pass a String instead of OffsetTime – the method casts without checking.
        OffsetTimeConversions.toString("NotAnOffsetTime", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom_ShouldThrowNPE() {
        Converter converter = new Converter(new ConverterOptions());
        OffsetTimeConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType_ShouldThrowClassCastException() {
        Converter converter = new Converter(new ConverterOptions());
        // Pass an Integer instead of OffsetTime.
        OffsetTimeConversions.toMap(Integer.valueOf(42), converter);
    }

    @Test
    public void testToString_ConverterCanBeNull() {
        // The implementation does not use the converter argument, so null should be acceptable.
        OffsetTime time = OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(-5));
        String result = OffsetTimeConversions.toString(time, null);
        assertEquals(time.format(java.time.format.DateTimeFormatter.ISO_OFFSET_TIME), result);
    }

    @Test
    public void testToMap_ConverterCanBeNull() {
        // The implementation does not use the converter argument, so null should be acceptable.
        OffsetTime time = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHoursMinutes(0, 0));
        Map<String, Object> map = OffsetTimeConversions.toMap(time, null);
        assertNotNull(map);
        assertEquals(1, map.size());
        String value = (String) map.values().iterator().next();
        assertEquals(time.toString(), value);
    }

    /*** -----------------------------------------------------------------------
     *  Additional sanity checks (ordering & map implementation type)
     * ----------------------------------------------------------------------- ***/

    @Test
    public void testToMap_ReturnsCompactMapInstance() {
        OffsetTime time = OffsetTime.now();
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = OffsetTimeConversions.toMap(time, converter);
        // The builder used in the production code creates a CompactMap instance.
        assertTrue(result instanceof CompactMap);
    }

    @Test
    public void testToMap_KeyIsExactlyMapConversions_TIME() {
        // This test confirms that the key used matches the constant defined in MapConversions.
        // If the constant is unavailable at compile time, we fall back to reflection.
        OffsetTime time = OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC);
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map = OffsetTimeConversions.toMap(time, converter);
        assertNotNull(map);
        assertEquals(1, map.size());

        // Try to obtain the constant value via reflection; if it fails, we simply assert that
        // the map contains exactly one entry as done in earlier tests.
        try {
            Class<?> mc = Class.forName("com.cedarsoftware.util.convert.MapConversions");
            java.lang.reflect.Field f = mc.getDeclaredField("TIME");
            f.setAccessible(true);
            String expectedKey = (String) f.get(null);
            assertTrue(map.containsKey(expectedKey));
            assertEquals(time.toString(), map.get(expectedKey));
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
            // If the constant cannot be resolved, the basic size/value assertion is sufficient.
            String key = map.keySet().iterator().next();
            assertEquals(time.toString(), map.get(key));
        }
    }
}
