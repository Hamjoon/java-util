package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TrackingMap}.
 */
public class TrackingMap_equals_8_SBDUTest {

    @Test
    public void testEquals() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // 1. Equality with another Map that has the same entries (different concrete type)
        Map<String, Integer> sameContent = new HashMap<>();
        sameContent.put("one", 1);
        sameContent.put("two", 2);
        assertTrue("TrackingMap should be equal to another Map with identical entries",
                trackingMap.equals(sameContent));

        // 2. Inequality when the other Map has different content
        Map<String, Integer> differentContent = new HashMap<>();
        differentContent.put("one", 1); // missing "two"
        assertFalse("TrackingMap should not be equal to a Map with different entries",
                trackingMap.equals(differentContent));

        // 3. Inequality when the other object is not a Map
        String notAMap = "I am not a map";
        assertFalse("TrackingMap should not be equal to a non‑Map object",
                trackingMap.equals(notAMap));

        // 4. Inequality when the other object is null
        assertFalse("TrackingMap should not be equal to null",
                trackingMap.equals(null));
    }
}
