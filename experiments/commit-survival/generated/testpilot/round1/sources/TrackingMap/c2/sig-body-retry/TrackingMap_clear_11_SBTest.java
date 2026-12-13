package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that both the underlying map and the set of
 * read keys are emptied after invoking {@code clear()}.
 */
public class TrackingMap_clear_11_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Populate the map
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        assertEquals(3, trackingMap.size());

        // Access some keys to populate the read‑keys set
        assertEquals(Integer.valueOf(1), trackingMap.get("one"));
        assertEquals(Integer.valueOf(3), trackingMap.get("three"));

        // Verify that the read‑keys set contains the accessed keys
        Set<String> readKeys = trackingMap.getReadKeySet();   // <-- corrected method name
        assertTrue(readKeys.contains("one"));
        assertTrue(readKeys.contains("three"));
        assertEquals(2, readKeys.size());

        // Act: clear the map
        trackingMap.clear();

        // Assert: the underlying map is empty
        assertTrue(trackingMap.isEmpty());
        assertEquals(0, trackingMap.size());

        // Assert: the read‑keys set has been cleared as well
        assertTrue(trackingMap.getReadKeySet().isEmpty());   // <-- corrected method name
    }
}
