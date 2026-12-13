package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_STest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with some initial data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert: the wrapped map is the same instance we supplied
        assertSame("getWrappedMap should return the original backing map", backingMap, wrapped);

        // The contents of the wrapped map must be visible through the TrackingMap
        assertEquals("TrackingMap should reflect the initial entries", 2, trackingMap.size());
        assertTrue("TrackingMap should contain key 'one'", trackingMap.containsKey("one"));
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), trackingMap.get("one"));

        // Mutate the wrapped map directly and verify the TrackingMap sees the change
        wrapped.put("three", 3);
        assertEquals("TrackingMap size should increase after mutating the wrapped map", 3, trackingMap.size());
        assertTrue("TrackingMap should now contain key 'three'", trackingMap.containsKey("three"));
        assertEquals("Value for key 'three' should be 3", Integer.valueOf(3), trackingMap.get("three"));

        // Mutate via the TrackingMap and verify the wrapped map sees the change
        trackingMap.put("four", 4);
        assertEquals("Wrapped map size should increase after mutating the TrackingMap", 4, wrapped.size());
        assertTrue("Wrapped map should now contain key 'four'", wrapped.containsKey("four"));
        assertEquals("Value for key 'four' should be 4", Integer.valueOf(4), wrapped.get("four"));
    }
}
