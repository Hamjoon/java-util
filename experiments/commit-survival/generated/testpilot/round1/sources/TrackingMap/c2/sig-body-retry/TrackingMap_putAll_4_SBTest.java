package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a TrackingMap with some initial entries
        // TrackingMap does not have a no‑arg constructor, so we provide an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("a", 1);
        trackingMap.put("b", 2);

        // Create a source map that will be merged into the TrackingMap.
        // It contains a new key ("c") and an existing key ("b") with a different value.
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should overwrite the existing value for "b"
        source.put("c", 3);  // new entry

        // Act: invoke putAll
        trackingMap.putAll(source);

        // Assert: the map now contains the merged entries with the correct values.
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), trackingMap.get("a"));
        assertEquals("Value for key 'b' should be overwritten by source map", Integer.valueOf(20), trackingMap.get("b"));
        assertEquals("Value for key 'c' should be added from source map", Integer.valueOf(3), trackingMap.get("c"));
        assertEquals("Map size should reflect three distinct keys after putAll", 3, trackingMap.size());

        // Additionally verify that the source map itself is unchanged (putAll must not modify the argument)
        assertEquals("Source map should still contain its original entries", Integer.valueOf(20), source.get("b"));
        assertEquals("Source map should still contain its original entries", Integer.valueOf(3), source.get("c"));
        assertEquals("Source map should have exactly two entries", 2, source.size());
    }
}
