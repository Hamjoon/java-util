package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class MapConversions_toAtomicInteger_15_STest {

    @Test
    public void testToAtomicInteger() {
        // Simple numeric conversion from Integer wrapped in a map
        Map<String, Object> intMap = new HashMap<>();
        intMap.put("value", 42);
        AtomicInteger fromInt = MapConversions.toAtomicInteger(intMap, null);
        assertNotNull("Conversion from Integer map should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 42, fromInt.get());

        // Conversion from a numeric String wrapped in a map
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("value", "123");
        AtomicInteger fromString = MapConversions.toAtomicInteger(stringMap, null);
        assertNotNull("Conversion from numeric String map should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 123, fromString.get());

        // Conversion from a Long (should be narrowed to int) wrapped in a map
        Map<String, Object> longMap = new HashMap<>();
        longMap.put("value", 9876543210L);
        AtomicInteger fromLong = MapConversions.toAtomicInteger(longMap, null);
        assertNotNull("Conversion from Long map should not be null", fromLong);
        assertEquals("AtomicInteger value should be the int value of the Long input",
                (int) 9876543210L, fromLong.get());

        // Null input should result in null output
        AtomicInteger fromNull = MapConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
