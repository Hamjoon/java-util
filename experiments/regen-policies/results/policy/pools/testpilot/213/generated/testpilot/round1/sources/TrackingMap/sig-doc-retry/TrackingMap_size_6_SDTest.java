package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SDTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify initial size is zero
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add two distinct entries and verify size increments correctly
        map.put("first", 1);
        map.put("second", 2);
        assertEquals("Map should contain 2 entries after two puts", 2, map.size());

        // Adding a value for an existing key should NOT change the size
        map.put("first", 10);
        assertEquals("Replacing value for existing key should keep size unchanged", 2, map.size());

        // Remove one entry and verify size decrements
        map.remove("second");
        assertEquals("Map should contain 1 entry after removal", 1, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
