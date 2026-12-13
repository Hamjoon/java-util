package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class TrackingMap_size_6_SBUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify initial size
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size after one put should be 1", 1, map.size());

        // Add another entry and verify size increments again
        map.put("two", 2);
        assertEquals("Size after two puts should be 2", 2, map.size());

        // Remove an entry and verify size decrements
        map.remove("one");
        assertEquals("Size after removing one entry should be 1", 1, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());

        // Bulk putAll operation and verify size reflects the added entries
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("alpha", 10);
        bulk.put("beta", 20);
        bulk.put("gamma", 30);
        map.putAll(bulk);
        assertEquals("Size after putAll should match bulk map size", bulk.size(), map.size());

        // Remove all entries via iterator and verify size becomes 0 again
        map.keySet().removeAll(bulk.keySet());
        assertEquals("Size after removing all entries should be 0", 0, map.size());
    }
}
