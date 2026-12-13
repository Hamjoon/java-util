package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#putAll(Map)}.
 */
public class TrackingMap_putAll_4_SDTest {

    @Test
    public void testPutAll() {
        // Create a TrackingMap and populate it with an initial entry.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        trackingMap.put("a", 1);

        // Prepare a source map that contains a new key and an existing key with a new value.
        Map<String, Integer> source = new HashMap<String, Integer>();
        source.put("b", 2);          // new entry
        source.put("a", 10);         // existing entry, new value

        // Verify normal putAll behaviour.
        trackingMap.putAll(source);

        // The existing key should have been updated.
        assertEquals(Integer.valueOf(10), trackingMap.get("a"));
        // The new key should have been added.
        assertEquals(Integer.valueOf(2), trackingMap.get("b"));
        // The map should now contain exactly two entries.
        assertEquals(2, trackingMap.size());

        // Verify that a null argument causes a NullPointerException.
        try {
            trackingMap.putAll(null);
            fail("Expected NullPointerException when calling putAll(null)");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
