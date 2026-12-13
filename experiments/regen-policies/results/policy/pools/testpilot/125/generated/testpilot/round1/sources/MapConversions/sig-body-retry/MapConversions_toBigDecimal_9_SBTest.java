package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toBigDecimal(Object, Converter)}.
 * The {@code Converter} argument is not required for the simple conversions exercised here,
 * so we pass {@code null}.  The {@code toBigDecimal} implementation expects the source
 * object to be a {@link Map} whose single entry contains the value to be converted.
 * Therefore each test case wraps the value in a {@link HashMap} before invoking the method.
 */
public class MapConversions_toBigDecimal_9_SBTest {

    private static final String KEY = "value";

    @Test
    public void testToBigDecimal() {
        // 1. Input is already a BigDecimal – should be returned unchanged.
        BigDecimal original = new BigDecimal("12345.6789");
        Map<String, Object> map = new HashMap<>();
        map.put(KEY, original);
        BigDecimal result = MapConversions.toBigDecimal(map, null);
        assertSame("When the source object is a BigDecimal the same instance should be returned",
                original, result);

        // 2. Input is a numeric String – should be parsed to a BigDecimal.
        String numericString = "9876.54321";
        map = new HashMap<>();
        map.put(KEY, numericString);
        result = MapConversions.toBigDecimal(map, null);
        assertEquals("String numeric value should be converted to BigDecimal",
                new BigDecimal(numericString), result);

        // 3. Input is an Integer – should be converted to a BigDecimal with the same value.
        Integer intValue = 42;
        map = new HashMap<>();
        map.put(KEY, intValue);
        result = MapConversions.toBigDecimal(map, null);
        assertEquals("Integer value should be converted to BigDecimal",
                BigDecimal.valueOf(intValue.longValue()), result);

        // 4. Input is a Double – should be converted preserving the exact decimal representation.
        Double doubleValue = 3.14159;
        map = new HashMap<>();
        map.put(KEY, doubleValue);
        result = MapConversions.toBigDecimal(map, null);
        assertEquals("Double value should be converted to BigDecimal",
                new BigDecimal(doubleValue.toString()), result);
    }
}
