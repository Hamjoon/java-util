package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_STest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its initial size
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments to 1
        map.put("one", 1);
        assertEquals("Size should be 1 after adding one entry", 1, map.size());

        // Add multiple entries and verify size reflects the total count
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        assertEquals("Size should be 4 after adding four entries total", 4, map.size());

        // Overwrite an existing key and ensure size does not change
        map.put("two", 22);
        assertEquals("Size should remain 4 when overwriting an existing key", 4, map.size());

        // Remove an entry and verify size decrements
        map.remove("three");
        assertEquals("Size should be 3 after removing one entry", 3, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Size should be 0 after clearing the map", 0, map.size());
    }
}
