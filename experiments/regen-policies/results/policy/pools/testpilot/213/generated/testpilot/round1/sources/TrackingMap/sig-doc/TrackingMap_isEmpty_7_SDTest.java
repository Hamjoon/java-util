package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SDTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<>();

        // Initially the map should be empty
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add an entry and verify the map is no longer empty
        map.put("key1", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("key1");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear the map, and verify emptiness
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
