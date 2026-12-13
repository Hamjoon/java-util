package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SBDTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the size should be 0
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add two distinct entries
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should have size 2 after adding two entries", 2, map.size());

        // Adding a value for an existing key should not change the size
        map.put("one", 10);
        assertEquals("Map size should remain 2 when updating an existing key", 2, map.size());

        // Remove one key and verify size decreases
        map.remove("two");
        assertEquals("Map should have size 1 after removing one key", 1, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Map should have size 0 after clear()", 0, map.size());
    }
}
