package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#getWrappedMap()}.
 */
public class TrackingMap_getWrappedMap_20_SBDTest {

    @Test
    public void testGetWrappedMap() {
        // Arrange: create a backing map with some data
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);

        // Act: create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);
        Map<String, Integer> wrappedMap = trackingMap.getWrappedMap();

        // Assert: the returned map is the exact same instance that was supplied
        assertSame("getWrappedMap should return the original map instance", backingMap, wrappedMap);

        // Additional sanity check: modifications through the wrapped map are visible via the TrackingMap
        wrappedMap.put("three", 3);
        assertEquals("Modification through wrapped map must be reflected in TrackingMap",
                Integer.valueOf(3), trackingMap.get("three"));
    }
}
