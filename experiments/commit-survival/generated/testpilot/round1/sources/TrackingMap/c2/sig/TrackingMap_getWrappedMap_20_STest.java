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
        // Arrange: create a backing map and a TrackingMap that wraps it
        Map<String, Integer> backingMap = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);

        // Act: put a value via the TrackingMap and retrieve the wrapped map
        trackingMap.put("one", 1);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert: the wrapped map is the same instance we supplied
        assertSame("Wrapped map should be the original backing map", backingMap, wrapped);
        // The entry added through TrackingMap must be visible in the wrapped map
        assertEquals("Wrapped map should contain the entry added via TrackingMap",
                Integer.valueOf(1), wrapped.get("one"));

        // Further mutate the wrapped map directly
        wrapped.put("two", 2);

        // The mutation must be reflected in the TrackingMap view
        assertEquals("TrackingMap should reflect changes made directly to the wrapped map",
                Integer.valueOf(2), trackingMap.get("two"));
    }
}
