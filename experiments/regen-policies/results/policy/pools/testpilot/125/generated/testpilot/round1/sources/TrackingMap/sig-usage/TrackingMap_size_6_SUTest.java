package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class TrackingMap_size_6_SUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add two distinct entries
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("Size after adding two entries", 2, map.size());

        // Adding a value for an existing key should not change the size
        map.put("a", 10);
        assertEquals("Size should remain unchanged when updating an existing key", 2, map.size());

        // Remove a key and verify size decrement
        map.remove("b");
        assertEquals("Size after removing one key", 1, map.size());

        // Clear the map and verify size resets to zero
        map.clear();
        assertEquals("Size after clear()", 0, map.size());

        // Bulk putAll should correctly reflect the number of distinct keys added
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 5);
        other.put("y", 6);
        other.put("z", 7);
        map.putAll(other);
        assertEquals("Size after putAll with three distinct entries", 3, map.size());
    }
}
