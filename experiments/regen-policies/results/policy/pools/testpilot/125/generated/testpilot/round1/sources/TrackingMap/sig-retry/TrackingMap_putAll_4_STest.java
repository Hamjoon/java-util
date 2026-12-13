package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#putAll(Map)}.
 */
public class TrackingMap_putAll_4_STest {

    @Test
    public void testPutAll() {
        // Arrange – create a TrackingMap with some initial entries
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>();
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);

        // Act – putAll a map that overwrites an existing key and adds a new one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20);   // should replace the existing value for "b"
        source.put("c", 3);    // new entry
        trackingMap.putAll(source);

        // Assert – verify that the map now contains the expected entries
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), trackingMap.get("a"));
        assertEquals("Value for key 'b' should be replaced by putAll", Integer.valueOf(20), trackingMap.get("b"));
        assertEquals("Value for key 'c' should be added by putAll", Integer.valueOf(3), trackingMap.get("c"));
        assertEquals("Map size should reflect the three distinct keys", 3, trackingMap.size());

        // Act – putAll an empty map and ensure nothing changes
        Map<String, Integer> empty = new HashMap<>();
        trackingMap.putAll(empty);

        // Assert – map state must be unchanged after putting an empty map
        assertEquals("Map size should stay the same after putting an empty map", 3, trackingMap.size());
        assertEquals("Value for key 'a' should still be 1", Integer.valueOf(1), trackingMap.get("a"));
        assertEquals("Value for key 'b' should still be 20", Integer.valueOf(20), trackingMap.get("b"));
        assertEquals("Value for key 'c' should still be 3", Integer.valueOf(3), trackingMap.get("c"));
    }
}
