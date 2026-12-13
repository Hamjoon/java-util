package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SDUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // Initially it should be empty
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Add a single entry and verify it is no longer empty
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify it becomes empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries using putAll and verify non‑empty state
        map.putAll(java.util.Collections.singletonMap("two", 2));
        assertFalse("Map should not be empty after putAll", map.isEmpty());

        // Clear the map and verify it is empty
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
