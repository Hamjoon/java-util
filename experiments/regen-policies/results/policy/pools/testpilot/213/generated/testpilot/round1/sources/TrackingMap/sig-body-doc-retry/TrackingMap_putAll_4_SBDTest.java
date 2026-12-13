package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#putAll(Map)}.
 */
public class TrackingMap_putAll_4_SBDTest {

    @Test
    public void testPutAll() {
        // Arrange: create a TrackingMap with some initial entries
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>();
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);

        // Act: putAll with a map that overwrites one key and adds a new one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should replace existing value
        source.put("c", 3);  // new entry
        trackingMap.putAll(source);

        // Assert: verify that the map now contains the expected entries
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), trackingMap.get("a"));
        assertEquals("Value for key 'b' should be replaced by putAll", Integer.valueOf(20), trackingMap.get("b"));
        assertEquals("Value for key 'c' should be added by putAll", Integer.valueOf(3), trackingMap.get("c"));
        assertEquals("Map size should reflect three distinct keys", 3, trackingMap.size());

        // Act & Assert: verify that a null argument results in NullPointerException
        try {
            trackingMap.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
