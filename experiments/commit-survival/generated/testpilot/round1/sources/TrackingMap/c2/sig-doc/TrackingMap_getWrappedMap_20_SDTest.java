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
        // Arrange: create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> returnedMap = trackingMap.getWrappedMap();

        // Assert: the returned map is the exact same instance that was supplied
        assertSame("getWrappedMap should return the original map instance", backingMap, returnedMap);

        // Further sanity checks: modifications through either reference are reflected in the other
        returnedMap.put("three", 3);
        assertEquals("Modification via the wrapped map must be visible through TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));

        trackingMap.put("four", 4);
        assertEquals("Modification via TrackingMap must be visible through the wrapped map",
                Integer.valueOf(4), backingMap.get("four"));
    }
}
