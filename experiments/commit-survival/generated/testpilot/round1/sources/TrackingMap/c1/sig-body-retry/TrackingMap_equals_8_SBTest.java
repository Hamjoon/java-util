package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TrackingMap}.
 */
public class TrackingMap_equals_8_SBTest {

    @Test
    public void testEquals() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);

        // Create a regular HashMap with the same entries.
        Map<String, Integer> sameMap = new HashMap<>();
        sameMap.put("one", 1);
        sameMap.put("two", 2);
        sameMap.put("three", 3);

        // Equality should succeed when the other object is a Map with equal contents.
        assertTrue("TrackingMap should be equal to a Map with the same entries",
                trackingMap.equals(sameMap));

        // Equality should be false when the other Map has different contents.
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);
        differentMap.put("two", 22); // different value
        assertFalse("TrackingMap should not be equal to a Map with different entries",
                trackingMap.equals(differentMap));

        // Equality should be false when the other object is not a Map.
        String notAMap = "I am not a map";
        assertFalse("TrackingMap should not be equal to a non‑Map object",
                trackingMap.equals(notAMap));

        // Equality should be false when the other object is null.
        assertFalse("TrackingMap should not be equal to null",
                trackingMap.equals(null));
    }
}
