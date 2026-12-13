package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#clear()} method.
 */
public class TrackingMap_clear_11_SUTest {

    @Test
    public void testClear() {
        // Create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backingMap = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);

        // Populate the map with some entries
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);

        // Verify the map contains the entries
        assertEquals(3, trackingMap.size());
        assertTrue(trackingMap.containsKey("one"));
        assertTrue(trackingMap.containsKey("two"));
        assertTrue(trackingMap.containsKey("three"));

        // Clear the map
        trackingMap.clear();

        // After clear the map must be empty
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());

        // All previously stored keys should now be absent
        assertNull(trackingMap.get("one"));
        assertNull(trackingMap.get("two"));
        assertNull(trackingMap.get("three"));

        // Calling clear on an already empty map should leave it empty and not throw
        trackingMap.clear();
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
    }
}
