package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#size()}.
 */
public class TrackingMap_size_6_SDUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its size is zero.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add a single entry and verify size increments.
        map.put("one", 1);
        assertEquals("Map should have size 1 after one put", 1, map.size());

        // Add several more entries.
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three puts", 3, map.size());

        // Overwrite an existing key – size must stay the same.
        map.put("two", 22);
        assertEquals("Overwriting an existing key must not change size", 3, map.size());

        // Remove a key and verify size decrements.
        map.remove("one");
        assertEquals("Map should have size 2 after a removal", 2, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should be empty after clear", 0, map.size());

        // Verify that size reflects bulk operations.
        map.putAll(Map.of("a", 10, "b", 20, "c", 30, "d", 40));
        assertEquals("Map should have size 4 after putAll", 4, map.size());

        // Remove a collection of keys via keySet().removeAll()
        map.keySet().removeAll(java.util.Set.of("b", "c"));
        assertEquals("Map should have size 2 after bulk removal", 2, map.size());
    }
}
