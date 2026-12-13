package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class TrackingMap_getWrappedMap_20_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a known backing map and a TrackingMap that wraps it
        Map<String, String> backing = new HashMap<>();
        backing.put("key1", "value1");
        TrackingMap<String, String> trackingMap = new TrackingMap<>(backing);

        // Act: retrieve the wrapped map
        Map<String, String> wrapped = trackingMap.getWrappedMap();

        // Assert: the wrapped map should be the exact same instance as the backing map
        assertSame("Wrapped map should be the same instance as the backing map", backing, wrapped);

        // Changes made through the wrapped map must be visible via the TrackingMap
        wrapped.put("key2", "value2");
        assertEquals("value2", trackingMap.get("key2"));

        // Changes made through the TrackingMap must be reflected in the wrapped map
        trackingMap.put("key3", "value3");
        assertEquals("value3", wrapped.get("key3"));

        // Subsequent calls to getWrappedMap should return the same instance
        assertSame("Subsequent calls should return the same wrapped map instance", wrapped, trackingMap.getWrappedMap());
    }
}
