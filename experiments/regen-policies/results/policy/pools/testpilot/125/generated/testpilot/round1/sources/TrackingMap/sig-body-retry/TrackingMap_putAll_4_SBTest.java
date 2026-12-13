package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a TrackingMap with an initial entry
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("a", 1);

        // Prepare a map to be added – includes a new key, another new key,
        // and a key that already exists in the TrackingMap (to test replacement)
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("c", 3);
        source.put("a", 10); // this should replace the existing value for "a"

        // Act: invoke putAll
        trackingMap.putAll(source);

        // Assert: all entries are present and the existing key was replaced
        assertEquals(Integer.valueOf(10), trackingMap.get("a"));
        assertEquals(Integer.valueOf(2), trackingMap.get("b"));
        assertEquals(Integer.valueOf(3), trackingMap.get("c"));
        assertEquals(3, trackingMap.size());

        // Additional check: putting an empty map does not alter the map
        Map<String, Integer> empty = new HashMap<>();
        trackingMap.putAll(empty);
        assertEquals(3, trackingMap.size());
    }
}
