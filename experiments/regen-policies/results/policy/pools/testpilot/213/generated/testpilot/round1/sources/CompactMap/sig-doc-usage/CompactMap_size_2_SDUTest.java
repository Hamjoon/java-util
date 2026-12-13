package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_size_2_SDUTest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify size is 0
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("New map should be empty", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Map should contain 1 entry after one put", 1, map.size());

        // Add multiple entries and verify size reflects total count
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain 3 entries after three puts", 3, map.size());

        // Remove an entry and verify size decrements
        map.remove("two");
        assertEquals("Map should contain 2 entries after removing one", 2, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());

        // Verify that putAll correctly updates size
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        other.put("b", 20);
        other.put("c", 30);
        map.putAll(other);
        assertEquals("Map size should match number of entries added via putAll", other.size(), map.size());

        // Verify that putting an existing key does not change size
        map.put("a", 100);
        assertEquals("Replacing an existing key should not change size", other.size(), map.size());
    }
}
