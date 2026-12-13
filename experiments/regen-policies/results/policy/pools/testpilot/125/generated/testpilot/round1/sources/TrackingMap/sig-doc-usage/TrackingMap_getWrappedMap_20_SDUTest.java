package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SDUTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with a known entry
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert: the returned map is the exact same instance we supplied
        assertSame("getWrappedMap() should return the original backing map instance", backing, wrapped);

        // Mutate the wrapped map and verify the change is visible through the TrackingMap
        wrapped.put("beta", 2);
        assertEquals("Value added via wrapped map should be visible in TrackingMap",
                Integer.valueOf(2), trackingMap.get("beta"));

        // Mutate the TrackingMap and verify the change is reflected in the wrapped map
        trackingMap.put("gamma", 3);
        assertEquals("Value added via TrackingMap should be visible in wrapped map",
                Integer.valueOf(3), wrapped.get("gamma"));
    }
}
