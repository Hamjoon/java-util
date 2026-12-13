package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#isEmpty()}.
 */
public class TrackingMap_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<>();

        // Initially the map must be empty
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add a single entry and verify the map is no longer empty
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("key");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add two entries, clear the map and verify emptiness
        map.put("first", 1);
        map.put("second", 2);
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
