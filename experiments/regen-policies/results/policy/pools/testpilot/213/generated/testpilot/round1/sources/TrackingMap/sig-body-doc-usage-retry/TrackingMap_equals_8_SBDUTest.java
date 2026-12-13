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
        // TrackingMap does not provide a no‑arg constructor, so we initialise it with an empty HashMap.
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);

        // 1. Equality with a regular HashMap having the same entries
        Map<String, Integer> hashMapSame = new HashMap<>();
        hashMapSame.put("a", 1);
        hashMapSame.put("b", 2);
        assertTrue("TrackingMap should be equal to a HashMap with identical entries",
                tm.equals(hashMapSame));
        // HashMap's equals also checks map contents, so the reverse should be true
        assertTrue("HashMap should be equal to a TrackingMap with identical entries",
                hashMapSame.equals(tm));

        // 2. Equality with another TrackingMap having the same entries
        TrackingMap<String, Integer> tmCopy = new TrackingMap<>(new HashMap<>());
        tmCopy.put("a", 1);
        tmCopy.put("b", 2);
        assertTrue("Two TrackingMaps with identical entries should be equal",
                tm.equals(tmCopy));

        // 3. Inequality when the other map has different content
        Map<String, Integer> hashMapDiff = new HashMap<>();
        hashMapDiff.put("a", 1);
        hashMapDiff.put("c", 3);
        assertFalse("TrackingMap should not be equal to a map with different entries",
                tm.equals(hashMapDiff));

        // 4. Inequality with null
        assertFalse("TrackingMap should not be equal to null", tm.equals(null));

        // 5. Inequality with a non‑Map object
        String notAMap = "I am not a map";
        assertFalse("TrackingMap should not be equal to an object that is not a Map",
                tm.equals(notAMap));
    }
}
