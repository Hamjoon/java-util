package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#equals(Object)}.
 */
public class TrackingMap_equals_8_SBUTest {

    @Test
    public void testEquals() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not provide a no‑arg constructor, so we initialise it with an empty HashMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);

        // 1. Equality with another TrackingMap having the same entries
        TrackingMap<String, Integer> sameTrackingMap = new TrackingMap<>(new HashMap<>());
        sameTrackingMap.put("one", 1);
        sameTrackingMap.put("two", 2);
        sameTrackingMap.put("three", 3);
        assertTrue("TrackingMap should be equal to another TrackingMap with identical contents",
                trackingMap.equals(sameTrackingMap));

        // 2. Equality with a plain HashMap having the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put("three", 3);
        assertTrue("TrackingMap should be equal to a regular Map with identical contents",
                trackingMap.equals(plainMap));

        // 3. Inequality when the other map has different content
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);
        differentMap.put("two", 99); // different value
        differentMap.put("three", 3);
        assertFalse("TrackingMap should not be equal to a Map with different values",
                trackingMap.equals(differentMap));

        // 4. Inequality when the other object is not a Map
        String notAMap = "I am not a map";
        assertFalse("TrackingMap should not be equal to a non‑Map object",
                trackingMap.equals(notAMap));

        // 5. Reflexivity
        assertTrue("TrackingMap should be equal to itself (reflexivity)",
                trackingMap.equals(trackingMap));

        // 6. Symmetry with a plain Map
        assertTrue("Equality should be symmetric with a plain Map",
                plainMap.equals(trackingMap));
    }
}
