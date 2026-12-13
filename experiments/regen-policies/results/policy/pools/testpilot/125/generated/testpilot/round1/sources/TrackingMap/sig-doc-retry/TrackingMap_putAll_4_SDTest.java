package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_putAll_4_SDTest {

    @Test
    public void testPutAll() {
        // Arrange – create a TrackingMap with an initial entry
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("a", 1);

        // Act – putAll a map containing new entries
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("c", 3);
        trackingMap.putAll(source);

        // Assert – original entry is still present and new entries are added
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        assertEquals(Integer.valueOf(2), trackingMap.get("b"));
        assertEquals(Integer.valueOf(3), trackingMap.get("c"));
        assertEquals(3, trackingMap.size());

        // Act & Assert – verify that a null argument causes NPE
        try {
            trackingMap.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
