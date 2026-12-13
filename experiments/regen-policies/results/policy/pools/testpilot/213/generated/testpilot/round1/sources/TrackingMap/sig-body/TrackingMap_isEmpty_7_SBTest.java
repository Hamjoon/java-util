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
        // Create a TrackingMap that wraps a simple HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the map should be empty
        assertTrue("Newly created TrackingMap must be empty", map.isEmpty());

        // Add an entry – the map should no longer be empty
        map.put("one", 1);
        assertFalse("TrackingMap should report non‑empty after a put", map.isEmpty());

        // Remove the entry – the map should be empty again
        map.remove("one");
        assertTrue("TrackingMap should be empty after removing the only entry", map.isEmpty());

        // Add two entries, clear the map, and verify emptiness again
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("TrackingMap should be non‑empty after adding two entries", map.isEmpty());

        map.clear();
        assertTrue("TrackingMap should be empty after clear()", map.isEmpty());
    }
}
