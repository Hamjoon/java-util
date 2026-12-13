package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SUTest {

    @Test
    public void testGetWrappedMap() {
        // arrange – create a backing map with a known entry
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);

        // act – create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // assert – the wrapped map should be the exact same instance we supplied
        assertSame("getWrappedMap() must return the original backing map instance", backing, wrapped);

        // further assert – changes made through the TrackingMap are visible via the wrapped map
        trackingMap.put("beta", 2);
        assertEquals("Value added via TrackingMap must appear in the wrapped map", Integer.valueOf(2), wrapped.get("beta"));

        // and vice‑versa – changes made directly on the wrapped map are visible through the TrackingMap
        wrapped.put("gamma", 3);
        assertEquals("Value added via wrapped map must appear in the TrackingMap", Integer.valueOf(3), trackingMap.get("gamma"));
    }
}
