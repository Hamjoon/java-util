package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#getWrappedMap()} method.
 */
public class TrackingMap_getWrappedMap_20_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Prepare a backing map with some initial data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map should be the exact same instance we supplied
        assertSame("Wrapped map should be the same instance as the backing map", backingMap, wrapped);

        // Changes made through the wrapped map must be visible via the TrackingMap
        wrapped.put("three", 3);
        assertEquals("Value added via wrapped map must be visible in TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));

        // Conversely, changes made via the TrackingMap must affect the wrapped map
        trackingMap.put("four", 4);
        assertEquals("Value added via TrackingMap must be visible in wrapped map",
                Integer.valueOf(4), wrapped.get("four"));

        // Verify that the original entries are still present
        assertEquals(Integer.valueOf(1), wrapped.get("one"));
        assertEquals(Integer.valueOf(2), trackingMap.get("two"));
    }
}
