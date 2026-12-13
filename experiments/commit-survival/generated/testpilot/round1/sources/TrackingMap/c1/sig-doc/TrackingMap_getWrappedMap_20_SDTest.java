package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_getWrappedMap_20_SDTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange – create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act – create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert – the wrapped map should be the exact same instance we supplied
        assertSame("getWrappedMap() must return the original map instance", backingMap, wrapped);
        // The contents must be identical
        assertEquals("Wrapped map should contain the initial entries", Integer.valueOf(1), wrapped.get("one"));
        assertEquals("Wrapped map should contain the initial entries", Integer.valueOf(2), wrapped.get("two"));

        // Mutate the TrackingMap and verify the change is reflected in the wrapped map
        trackingMap.put("three", 3);
        assertEquals("Mutation via TrackingMap must affect the wrapped map", Integer.valueOf(3), backingMap.get("three"));
        assertEquals("Wrapped map should now contain the new entry", Integer.valueOf(3), wrapped.get("three"));
    }
}
