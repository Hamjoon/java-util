package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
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
        // --- Setup a TrackingMap with some entries ---
        TrackingMap<String, Integer> map1 = new TrackingMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        // --- Compare with a regular Map having the same entries ---
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("TrackingMap should be equal to a Map with identical entries", map1.equals(hashMap));
        assertTrue("HashMap should be equal to a TrackingMap with identical entries", hashMap.equals(map1));

        // --- Compare with a different Map (different content) ---
        Map<String, Integer> otherMap = new HashMap<>();
        otherMap.put("a", 1);
        otherMap.put("c", 3);
        assertFalse("TrackingMap should not be equal to a Map with different entries", map1.equals(otherMap));

        // --- Compare with a non‑Map object ---
        assertFalse("TrackingMap should not be equal to an object that is not a Map", map1.equals("not a map"));

        // --- Compare with null ---
        assertFalse("TrackingMap should not be equal to null", map1.equals(null));

        // --- Compare with another TrackingMap having the same entries ---
        TrackingMap<String, Integer> map2 = new TrackingMap<>();
        map2.putAll(map1);
        assertTrue("Two TrackingMaps with identical entries should be equal", map1.equals(map2));

        // --- Modify the second TrackingMap and verify inequality ---
        map2.put("d", 4);
        assertFalse("TrackingMaps with different entries should not be equal", map1.equals(map2));
    }
}
