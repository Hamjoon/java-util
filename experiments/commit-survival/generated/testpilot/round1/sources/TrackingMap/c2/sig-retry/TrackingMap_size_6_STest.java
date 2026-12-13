package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_size_6_STest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its initial size.
        // TrackingMap does not have a no‑arg constructor, so we supply an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        assertEquals("Empty map should have size 0", 0, map.size());

        // Add two distinct entries and verify size increments.
        map.put("first", 1);
        map.put("second", 2);
        assertEquals("Map should contain 2 entries after two puts", 2, map.size());

        // Remove one entry and verify size decrements.
        map.remove("first");
        assertEquals("Map should contain 1 entry after removal", 1, map.size());

        // Put a value for an existing key; size should stay the same.
        map.put("second", 3);
        assertEquals("Replacing value for existing key must not change size", 1, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
