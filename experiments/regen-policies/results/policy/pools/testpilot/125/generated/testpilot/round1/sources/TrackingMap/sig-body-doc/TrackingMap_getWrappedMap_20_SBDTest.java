package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_getWrappedMap_20_SBDTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert: the wrapped map is the exact same instance that was supplied
        assertSame("TrackingMap should return the original map instance from getWrappedMap()", 
                   backingMap, wrapped);

        // Additional sanity check: modifications through the wrapped map are visible via the TrackingMap
        wrapped.put("three", 3);
        assertEquals("Modification through wrapped map must be reflected in TrackingMap",
                     Integer.valueOf(3), trackingMap.get("three"));
    }
}
