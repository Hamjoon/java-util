package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SBUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its size is zero
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add two entries and verify the size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should have size 2 after two puts", 2, map.size());

        // Remove one entry and verify the size decreases
        map.remove("one");
        assertEquals("Map should have size 1 after removing one entry", 1, map.size());

        // Clear the map and verify the size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
