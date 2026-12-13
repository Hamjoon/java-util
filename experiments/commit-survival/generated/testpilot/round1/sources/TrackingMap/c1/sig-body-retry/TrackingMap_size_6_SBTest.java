package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SBTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its size is zero.
        // TrackingMap does not provide a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        assertEquals("Empty map should have size 0", 0, map.size());

        // Add entries and verify size increments accordingly
        map.put("one", 1);
        assertEquals("Map should have size 1 after one insertion", 1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three insertions", 3, map.size());

        // Remove an entry and verify size decrements
        map.remove("two");
        assertEquals("Map should have size 2 after removal", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should have size 0 after clear", 0, map.size());
    }
}
