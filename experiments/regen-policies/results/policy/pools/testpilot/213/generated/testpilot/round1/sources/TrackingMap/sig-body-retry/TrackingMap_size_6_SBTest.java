package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_size_6_SBTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the size should be zero
        assertEquals("Initial size should be 0", 0, map.size());

        // Add two entries and verify the size increments correctly
        map.put("first", 1);
        map.put("second", 2);
        assertEquals("Size after adding two entries should be 2", 2, map.size());

        // Remove one entry and verify the size decrements
        map.remove("first");
        assertEquals("Size after removing one entry should be 1", 1, map.size());

        // Clear the map and verify the size returns to zero
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());
    }
}
