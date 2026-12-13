package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_getWrappedMap_20_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrappedMap = trackingMap.getWrappedMap();

        // Assert: the wrapped map is the exact same instance as the backing map
        assertSame("getWrappedMap should return the original backing map instance", backingMap, wrappedMap);

        // Further assert that changes through the wrapped map are visible via the TrackingMap
        wrappedMap.put("three", 3);
        assertEquals("Value added via wrapped map should be visible in TrackingMap", Integer.valueOf(3), trackingMap.get("three"));

        // And that changes through the TrackingMap are reflected in the wrapped map
        trackingMap.put("four", 4);
        assertEquals("Value added via TrackingMap should be visible in wrapped map", Integer.valueOf(4), wrappedMap.get("four"));
    }
}
