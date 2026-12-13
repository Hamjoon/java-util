package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_STest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap with an underlying HashMap.
        TrackingMap<String, String> trackingMap = new TrackingMap<>(new HashMap<>());

        // The wrapped map should never be null.
        Map<String, String> wrapped = trackingMap.getWrappedMap();
        assertNotNull("Wrapped map must not be null", wrapped);

        // The returned map must be the same instance on repeated calls.
        assertSame("Repeated calls must return the same instance",
                wrapped, trackingMap.getWrappedMap());

        // Mutating the wrapped map must be reflected in the TrackingMap.
        wrapped.put("alpha", "first");
        wrapped.put("beta", "second");

        // Verify that the TrackingMap sees the same entries.
        assertEquals("first", trackingMap.get("alpha"));
        assertEquals("second", trackingMap.get("beta"));
        assertEquals(2, trackingMap.size());

        // Verify that changes made through the TrackingMap are also visible
        // in the wrapped map (bidirectional view).
        trackingMap.put("gamma", "third");
        assertEquals("third", wrapped.get("gamma"));
        assertEquals(3, wrapped.size());
    }
}
