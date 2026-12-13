package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#size()} method.
 */
public class TrackingMap_size_6_SUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify initial size
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("a", 1);
        assertEquals("Size after one put should be 1", 1, map.size());

        // Add a second distinct entry
        map.put("b", 2);
        assertEquals("Size after two distinct puts should be 2", 2, map.size());

        // Put a value for an existing key – size must stay the same
        map.put("a", 3);
        assertEquals("Size should remain 2 when updating an existing key", 2, map.size());

        // Remove an existing key and verify size decrements
        map.remove("b");
        assertEquals("Size after removing one key should be 1", 1, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());

        // Populate another map and use putAll
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 10);
        other.put("y", 20);
        map.putAll(other);
        assertEquals("Size after putAll with two entries should be 2", 2, map.size());

        // Remove a non‑existent key – size must stay unchanged
        map.remove("nonexistent");
        assertEquals("Size should stay 2 when removing a missing key", 2, map.size());

        // Remove all entries one by one
        map.remove("x");
        map.remove("y");
        assertEquals("Size after removing all entries should be 0", 0, map.size());
    }
}
