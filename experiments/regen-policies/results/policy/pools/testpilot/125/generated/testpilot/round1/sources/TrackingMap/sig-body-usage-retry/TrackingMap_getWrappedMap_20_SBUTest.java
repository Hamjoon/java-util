package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class TrackingMap_getWrappedMap_20_SBUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a TrackingMap with an explicit backing map and populate it
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();

        // The wrapped map should be the same instance that the TrackingMap uses internally
        assertSame("Wrapped map should be the same instance as the internal map",
                wrapped, trackingMap.getWrappedMap());

        // The wrapped map must contain the entries that were put into the TrackingMap
        assertEquals("Wrapped map should contain the entry 'one' -> 1",
                Integer.valueOf(1), wrapped.get("one"));
        assertEquals("Wrapped map should contain the entry 'two' -> 2",
                Integer.valueOf(2), wrapped.get("two"));
        assertEquals("Wrapped map size should match the TrackingMap size",
                trackingMap.size(), wrapped.size());

        // Modifying the wrapped map should be reflected in the TrackingMap
        wrapped.put("three", 3);
        assertTrue("TrackingMap should reflect changes made to the wrapped map",
                trackingMap.containsKey("three"));
        assertEquals("Value for 'three' should be 3 in TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));

        // Removing an entry via the TrackingMap should affect the wrapped map as well
        trackingMap.remove("one");
        assertFalse("Wrapped map should no longer contain key 'one' after removal via TrackingMap",
                wrapped.containsKey("one"));
        assertEquals("Wrapped map size should be updated after removal",
                2, wrapped.size());
    }
}
