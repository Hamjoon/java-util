package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#getWrappedMap()} method.
 */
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

        // Assert: the returned map is the exact same instance that was supplied
        assertSame("getWrappedMap should return the original backing map instance", backingMap, wrapped);

        // Assert: the contents are identical
        assertEquals("Wrapped map should contain the same entries as the original", backingMap, wrapped);
        assertEquals(Integer.valueOf(1), wrapped.get("one"));
        assertEquals(Integer.valueOf(2), wrapped.get("two"));

        // Mutate the wrapped map and verify the change is visible through the TrackingMap
        wrapped.put("three", 3);
        assertTrue("TrackingMap should reflect changes made to the wrapped map", trackingMap.containsKey("three"));
        assertEquals(Integer.valueOf(3), trackingMap.get("three"));

        // Mutate the TrackingMap and verify the change is reflected in the wrapped map
        trackingMap.put("four", 4);
        assertTrue("Wrapped map should reflect changes made through TrackingMap", wrapped.containsKey("four"));
        assertEquals(Integer.valueOf(4), wrapped.get("four"));
    }
}
