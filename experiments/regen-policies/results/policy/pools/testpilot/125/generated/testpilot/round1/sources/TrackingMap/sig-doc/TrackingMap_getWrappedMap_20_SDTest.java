package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SDTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: wrap the backing map with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // Assert 1: the returned map is the exact same instance that was supplied
        assertSame("getWrappedMap should return the original map instance", backingMap, wrapped);

        // Assert 2: changes made through the wrapped map are visible via the TrackingMap
        wrapped.put("three", 3);
        assertEquals("Value added via wrapped map must be visible in TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));

        // Assert 3: changes made through the TrackingMap are reflected in the wrapped map
        trackingMap.put("four", 4);
        assertEquals("Value added via TrackingMap must be visible in wrapped map",
                Integer.valueOf(4), wrapped.get("four"));
    }
}
