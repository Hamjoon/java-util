package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_isEmpty_7_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap with an underlying HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the map must be empty
        assertTrue("A newly created TrackingMap should be empty", map.isEmpty());

        // Add a single entry and verify it is no longer empty
        map.put("one", 1);
        assertFalse("TrackingMap with one entry should not be empty", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("one");
        assertTrue("TrackingMap should be empty after removing its only entry", map.isEmpty());

        // Add multiple entries and verify non‑emptiness
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("TrackingMap with multiple entries should not be empty", map.isEmpty());

        // Clear the map and verify it is empty
        map.clear();
        assertTrue("TrackingMap should be empty after clear()", map.isEmpty());
    }
}
