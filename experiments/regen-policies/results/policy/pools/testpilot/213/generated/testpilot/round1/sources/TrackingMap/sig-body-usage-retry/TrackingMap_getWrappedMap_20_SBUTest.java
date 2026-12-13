package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SBUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>();
        trackingMap.put("alpha", 10);
        trackingMap.put("beta", 20);

        // Retrieve the underlying map
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map should contain the same entries
        assertEquals("Wrapped map should have same size as tracking map", 2, wrapped.size());
        assertEquals(Integer.valueOf(10), wrapped.get("alpha"));
        assertEquals(Integer.valueOf(20), wrapped.get("beta"));

        // Modifying the wrapped map must be reflected in the TrackingMap
        wrapped.put("gamma", 30);
        assertEquals("TrackingMap should see entry added via wrapped map", Integer.valueOf(30), trackingMap.get("gamma"));
        assertEquals("Size should increase after adding via wrapped map", 3, trackingMap.size());

        // Removing via TrackingMap must affect the wrapped map as well
        trackingMap.remove("alpha");
        assertFalse("Wrapped map should no longer contain a key removed from TrackingMap", wrapped.containsKey("alpha"));
        assertEquals("Size should decrease after removal via TrackingMap", 2, wrapped.size());

        // Subsequent calls must return the same underlying map instance
        assertSame("Subsequent calls to getWrappedMap() must return the same instance",
                wrapped, trackingMap.getWrappedMap());
    }
}
