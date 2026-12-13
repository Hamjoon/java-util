package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SBDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap backed by a regular HashMap and populate it with a known entry.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("alpha", 42);

        // Retrieve the wrapped map.
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map must not be null.
        assertNotNull("Wrapped map should not be null", wrapped);

        // It must be the exact same instance on repeated calls.
        assertSame("Wrapped map should be the same instance on each call",
                wrapped, trackingMap.getWrappedMap());

        // The wrapped map should contain the entry that was added via the TrackingMap.
        assertTrue("Wrapped map should contain the key added through TrackingMap",
                wrapped.containsKey("alpha"));
        assertEquals("Wrapped map should contain the correct value for the key",
                Integer.valueOf(42), wrapped.get("alpha"));

        // Mutate the wrapped map directly and verify the change is visible through the TrackingMap.
        wrapped.put("beta", 99);
        assertTrue("TrackingMap should reflect changes made directly to the wrapped map",
                trackingMap.containsKey("beta"));
        assertEquals("TrackingMap should return the value added directly to the wrapped map",
                Integer.valueOf(99), trackingMap.get("beta"));
    }
}
