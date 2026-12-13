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

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size after one put", 1, map.size());

        // Add more entries and verify cumulative size
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after three puts", 3, map.size());

        // Overwrite an existing key – size should remain unchanged
        map.put("one", 10);
        assertEquals("Size after overwriting existing key", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("two");
        assertEquals("Size after removing a key", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size after clear", 0, map.size());
    }
}
