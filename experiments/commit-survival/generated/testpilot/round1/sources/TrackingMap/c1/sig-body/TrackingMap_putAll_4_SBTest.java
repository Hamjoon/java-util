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
        // Arrange: create a TrackingMap with an initial entry
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>();
        trackingMap.put("key1", 10);

        // Create a source map that contains a new entry and an entry that will overwrite an existing one
        Map<String, Integer> source = new HashMap<>();
        source.put("key2", 20);   // new entry
        source.put("key1", 30);   // should replace the existing value for "key1"

        // Act: invoke putAll
        trackingMap.putAll(source);

        // Assert: the map now contains both entries, with the correct (overwritten) value
        assertEquals("The value for an existing key should be overwritten by putAll.", Integer.valueOf(30), trackingMap.get("key1"));
        assertEquals("The new key should be added by putAll.", Integer.valueOf(20), trackingMap.get("key2"));
        assertEquals("The map should contain exactly two entries after putAll.", 2, trackingMap.size());
    }
}
