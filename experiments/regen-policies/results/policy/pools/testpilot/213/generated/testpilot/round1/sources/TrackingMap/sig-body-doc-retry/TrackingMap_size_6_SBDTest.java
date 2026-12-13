package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_size_6_SBDTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap (backed by a HashMap) and verify size is 0
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add three entries and verify size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three puts", 3, map.size());

        // Overwrite an existing key and ensure size does not change
        map.put("two", 22);
        assertEquals("Overwriting an existing key should not change size", 3, map.size());

        // Remove a key and verify size decreases
        map.remove("one");
        assertEquals("Map should have size 2 after removing one entry", 2, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
