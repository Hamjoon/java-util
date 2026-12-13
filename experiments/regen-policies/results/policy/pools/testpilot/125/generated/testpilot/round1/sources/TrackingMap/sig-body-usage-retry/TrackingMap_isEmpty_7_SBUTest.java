package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // Initially the map should be empty
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // Add a single entry and verify the map is no longer empty
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear the map, and verify emptiness
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
