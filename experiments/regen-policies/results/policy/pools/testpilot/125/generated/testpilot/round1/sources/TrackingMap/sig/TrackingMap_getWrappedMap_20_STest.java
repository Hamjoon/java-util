package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_STest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with a known entry
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("alpha", 1);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);

        // Assert 1: the wrapped map returned is the exact same instance we supplied
        assertSame("getWrappedMap should return the original backing map instance",
                backingMap, trackingMap.getWrappedMap());

        // Assert 2: values present in the backing map are visible through the TrackingMap
        assertEquals("Value for key 'alpha' should be visible via TrackingMap",
                Integer.valueOf(1), trackingMap.get("alpha"));

        // Modify the backing map directly and verify the change is reflected in the TrackingMap
        backingMap.put("beta", 2);
        assertEquals("Value for key 'beta' added directly to backing map should be visible via TrackingMap",
                Integer.valueOf(2), trackingMap.get("beta"));

        // Modify the TrackingMap and verify the change propagates to the backing map
        trackingMap.put("gamma", 3);
        assertEquals("Value for key 'gamma' added via TrackingMap should be present in backing map",
                Integer.valueOf(3), backingMap.get("gamma"));
    }
}
