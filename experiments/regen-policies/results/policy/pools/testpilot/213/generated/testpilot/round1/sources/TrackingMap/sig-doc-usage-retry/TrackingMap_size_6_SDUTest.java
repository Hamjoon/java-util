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
        // Create an empty TrackingMap and verify initial size
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("New map should be empty", 0, map.size());

        // Add a single entry and verify size increments to 1
        map.put("one", 1);
        assertEquals("Map should contain one entry after first put", 1, map.size());

        // Add multiple entries and verify size reflects total count
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain three entries after three puts", 3, map.size());

        // Overwrite an existing key – size should stay the same
        map.put("one", 10);
        assertEquals("Overwriting an existing key must not change size", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("two");
        assertEquals("Map should contain two entries after removal", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());

        // Verify that size remains zero after attempting to remove a non‑existent key
        map.remove("nonexistent");
        assertEquals("Removing a non‑existent key must not affect size", 0, map.size());

        // Add entries again using putAll to ensure bulk operations affect size correctly
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("a", 1);
        bulk.put("b", 2);
        bulk.put("c", 3);
        map.putAll(bulk);
        assertEquals("Map should reflect size of bulk insertion", 3, map.size());
    }
}
