package com.cedarsoftware.util;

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
        // Create a backing map and a TrackingMap that wraps it
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Populate the TrackingMap (which will populate the backing map)
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map should not be null
        assertNotNull("Wrapped map should not be null", wrapped);

        // It should contain the same entries as the TrackingMap
        assertEquals("Wrapped map should contain key 'one'", Integer.valueOf(1), wrapped.get("one"));
        assertEquals("Wrapped map should contain key 'two'", Integer.valueOf(2), wrapped.get("two"));
        assertEquals("Wrapped map size should match TrackingMap size", trackingMap.size(), wrapped.size());

        // The returned map must be the exact same instance on subsequent calls
        assertSame("Subsequent calls must return the same map instance", wrapped, trackingMap.getWrappedMap());

        // Mutating the wrapped map should be reflected in the TrackingMap
        wrapped.put("three", 3);
        assertEquals("TrackingMap should see changes made to the wrapped map", Integer.valueOf(3), trackingMap.get("three"));
        assertTrue("TrackingMap should contain the new key after mutation", trackingMap.containsKey("three"));
        assertEquals("Size should increase after mutation", 3, trackingMap.size());

        // Mutating the TrackingMap should be reflected in the wrapped map
        trackingMap.put("four", 4);
        assertEquals("Wrapped map should see changes made via TrackingMap", Integer.valueOf(4), wrapped.get("four"));
        assertTrue("Wrapped map should contain the new key after mutation", wrapped.containsKey("four"));
        assertEquals("Size should increase after second mutation", 4, wrapped.size());
    }
}
