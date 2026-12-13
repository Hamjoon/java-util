package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TrackingMap_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap instance
        TrackingMap<String, Integer> map = new TrackingMap<>();

        // 1. A newly created map must be empty
        assertTrue("A new TrackingMap should be empty", map.isEmpty());

        // 2. After adding a single entry, the map must report non‑empty
        map.put("one", 1);
        assertFalse("TrackingMap with one entry should not be empty", map.isEmpty());

        // 3. Removing that entry should bring the map back to the empty state
        map.remove("one");
        assertTrue("TrackingMap should be empty after removing its only entry", map.isEmpty());

        // 4. Adding multiple entries must still result in a non‑empty map
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("TrackingMap with multiple entries should not be empty", map.isEmpty());

        // 5. Clearing the map must reset it to empty
        map.clear();
        assertTrue("TrackingMap should be empty after clear()", map.isEmpty());
    }
}
