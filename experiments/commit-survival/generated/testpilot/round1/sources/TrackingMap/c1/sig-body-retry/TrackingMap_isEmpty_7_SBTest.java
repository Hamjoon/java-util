package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // The map should be empty initially
        assertTrue("Map should be empty when created", map.isEmpty());

        // Add an entry and verify that the map is no longer empty
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify that the map becomes empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries and clear the map
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
