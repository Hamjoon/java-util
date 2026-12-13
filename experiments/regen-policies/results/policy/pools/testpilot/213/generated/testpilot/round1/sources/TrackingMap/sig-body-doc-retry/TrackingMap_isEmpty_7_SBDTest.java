package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap with explicit generic type arguments
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // The map should report being empty initially
        assertTrue("Map should be empty initially", map.isEmpty());

        // Add a single entry and verify the map is no longer empty
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify the map is empty again
        map.remove("key");
        assertTrue("Map should be empty after removing the entry", map.isEmpty());
    }
}
