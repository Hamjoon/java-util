package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SBDUTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // Initially the map should be empty
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size after one put should be 1", 1, map.size());

        // Add multiple entries
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after three puts should be 3", 3, map.size());

        // Remove an entry and verify size decrements
        map.remove("two");
        assertEquals("Size after removing one entry should be 2", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());
    }
}
