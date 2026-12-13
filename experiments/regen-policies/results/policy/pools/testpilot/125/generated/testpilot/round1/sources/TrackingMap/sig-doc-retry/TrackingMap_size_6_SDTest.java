package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SDTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify initial size is zero
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments to 1
        map.put("one", 1);
        assertEquals("Size should be 1 after one put", 1, map.size());

        // Add multiple distinct entries and verify size reflects the total count
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size should be 3 after three distinct puts", 3, map.size());

        // Updating an existing key should NOT change the size
        map.put("two", 22);
        assertEquals("Size should remain 3 after updating an existing key", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("one");
        assertEquals("Size should be 2 after removing one key", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size should be 0 after clear()", 0, map.size());
    }
}
