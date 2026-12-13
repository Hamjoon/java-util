package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap backed by an empty HashMap and populate it with a known entry.
        TrackingMap<String, String> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("alpha", "omega");

        // Retrieve the wrapped map.
        Map<String, String> wrapped = trackingMap.getWrappedMap();

        // The wrapped map must not be null.
        assertNotNull("Wrapped map should not be null", wrapped);

        // The wrapped map should contain the entry we added via the TrackingMap.
        assertEquals("Wrapped map should contain the entry added to TrackingMap",
                     "omega", wrapped.get("alpha"));

        // Subsequent calls to getWrappedMap should return the same instance.
        assertSame("Subsequent calls must return the same map instance",
                   wrapped, trackingMap.getWrappedMap());

        // Mutating the wrapped map should be reflected in the TrackingMap.
        wrapped.put("beta", "theta");
        assertEquals("Mutation of wrapped map must be visible through TrackingMap",
                     "theta", trackingMap.get("beta"));
    }
}
