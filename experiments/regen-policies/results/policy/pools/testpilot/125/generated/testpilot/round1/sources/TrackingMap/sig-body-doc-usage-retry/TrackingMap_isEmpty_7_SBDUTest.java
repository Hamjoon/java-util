package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // The map should report empty immediately after construction
        assertTrue("A newly created map must be empty", map.isEmpty());

        // Add a single entry and verify that the map is no longer empty
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify that the map becomes empty again
        map.remove("key");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add another entry, clear the map, and verify emptiness once more
        map.put("anotherKey", 99);
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
