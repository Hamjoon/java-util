package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SDTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap instance.
        // Use the raw constructor (TrackingMap has no zero‑arg generic constructor),
        // then assign it to a generically‑typed variable.
        @SuppressWarnings("unchecked")
        TrackingMap<String, Integer> map = new TrackingMap();

        // 1. The map should be empty right after construction
        assertTrue("A newly created map must be empty", map.isEmpty());

        // 2. After adding a single entry, isEmpty() must return false
        map.put("key", 42);
        assertFalse("Map with one entry must not be empty", map.isEmpty());

        // 3. Removing that entry should bring the map back to the empty state
        map.remove("key");
        assertTrue("Map should be empty after removing its only entry", map.isEmpty());

        // 4. Adding several entries and then clearing the map must also result in an empty map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertFalse("Map with multiple entries must not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
    }
}
