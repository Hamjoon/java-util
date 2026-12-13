package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        // Retrieve the wrapped map for the first time.
        Map<String, Integer> wrapped1 = trackingMap.getWrappedMap();

        // The wrapped map must not be null and must be empty initially.
        assertNotNull("Wrapped map should not be null", wrapped1);
        assertTrue("Wrapped map should be empty initially", wrapped1.isEmpty());

        // Adding an entry via the wrapped map must be visible through the TrackingMap.
        wrapped1.put("alpha", 10);
        assertEquals("TrackingMap should reflect entry added via wrapped map",
                Integer.valueOf(10), trackingMap.get("alpha"));
        assertEquals("TrackingMap size should be 1 after adding via wrapped map",
                1, trackingMap.size());

        // Adding an entry via the TrackingMap must be visible through the wrapped map.
        trackingMap.put("beta", 20);
        assertEquals("Wrapped map should reflect entry added via TrackingMap",
                Integer.valueOf(20), wrapped1.get("beta"));
        assertEquals("Wrapped map size should be 2 after adding via TrackingMap",
                2, wrapped1.size());

        // Subsequent calls to getWrappedMap must return the same instance.
        Map<String, Integer> wrapped2 = trackingMap.getWrappedMap();
        assertSame("Subsequent calls to getWrappedMap must return the same instance",
                wrapped1, wrapped2);
    }
}
