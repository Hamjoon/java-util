package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap with an underlying HashMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        // Retrieve the underlying map.
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map must never be null.
        assertNotNull("Wrapped map should not be null", wrapped);

        // Adding an entry through the TrackingMap must be visible in the wrapped map.
        trackingMap.put("alpha", 1);
        assertTrue("Wrapped map should contain key added via TrackingMap", wrapped.containsKey("alpha"));
        assertEquals("Value for key added via TrackingMap must match", Integer.valueOf(1), wrapped.get("alpha"));

        // Adding an entry directly to the wrapped map must be visible through the TrackingMap.
        wrapped.put("beta", 2);
        assertTrue("TrackingMap should contain key added directly to wrapped map", trackingMap.containsKey("beta"));
        assertEquals("Value for key added directly to wrapped map must match", Integer.valueOf(2), trackingMap.get("beta"));

        // The wrapped map returned should be the exact instance used internally.
        // Re‑fetch the wrapped map and compare references.
        Map<String, Integer> wrappedAgain = trackingMap.getWrappedMap();
        assertSame("Subsequent calls to getWrappedMap() must return the same instance", wrapped, wrappedAgain);
    }
}
