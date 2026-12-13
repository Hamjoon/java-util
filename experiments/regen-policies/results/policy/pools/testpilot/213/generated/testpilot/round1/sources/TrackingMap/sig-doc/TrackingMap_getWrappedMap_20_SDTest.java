package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#getWrappedMap()} method.
 */
public class TrackingMap_getWrappedMap_20_SDTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with a known entry
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("alpha", 1);

        // Act: wrap the backing map with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrappedMap = trackingMap.getWrappedMap();

        // Assert: the returned map is the exact same instance that was supplied
        assertSame("getWrappedMap should return the original backing map instance", backingMap, wrappedMap);

        // Additional sanity checks: modifications through either map are reflected in the other
        trackingMap.put("beta", 2);
        assertEquals("Modification via TrackingMap must affect the backing map", Integer.valueOf(2), backingMap.get("beta"));

        backingMap.put("gamma", 3);
        assertEquals("Modification via backing map must affect the TrackingMap view", Integer.valueOf(3), trackingMap.get("gamma"));
    }
}
