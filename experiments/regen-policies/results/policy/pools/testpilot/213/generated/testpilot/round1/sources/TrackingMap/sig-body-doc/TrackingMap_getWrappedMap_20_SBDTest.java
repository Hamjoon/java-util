package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SBDTest {

    @Test
    public void testGetWrappedMap() {
        // Create a known underlying map and populate it
        Map<String, Integer> underlying = new HashMap<>();
        underlying.put("one", 1);
        underlying.put("two", 2);

        // Construct a TrackingMap that wraps the underlying map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(underlying);

        // Retrieve the wrapped map via the method under test
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The returned map must be the exact same instance we supplied
        assertSame("getWrappedMap should return the original map instance", underlying, wrapped);

        // Changes made through the wrapped map must be visible through the TrackingMap
        wrapped.put("three", 3);
        assertEquals("Value added via wrapped map should be visible in TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));

        // Conversely, changes made through the TrackingMap must affect the underlying map
        trackingMap.put("four", 4);
        assertEquals("Value added via TrackingMap should be visible in underlying map",
                Integer.valueOf(4), underlying.get("four"));
    }
}
