package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#size()}.
 */
public class TrackingMap_size_6_SBDUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap using a backing HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the size should be zero
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Map should have size 1 after one put", 1, map.size());

        // Add multiple entries
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three puts", 3, map.size());

        // Overwrite an existing key – size should stay the same
        map.put("one", 10);
        assertEquals("Overwriting an existing key should not change size", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("two");
        assertEquals("Map should have size 2 after removing one key", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());

        // Bulk putAll from another map
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 100);
        other.put("b", 200);
        other.put("c", 300);
        map.putAll(other);
        assertEquals("Map should reflect size of putAll source", other.size(), map.size());

        // Remove all entries via keySet().clear()
        map.keySet().clear();
        assertEquals("Map should be empty after keySet().clear()", 0, map.size());
    }
}
