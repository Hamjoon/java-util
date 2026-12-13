package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TrackingMap}.
 */
public class TrackingMap_equals_8_SBDTest {

    @Test
    public void testEquals() {
        // Create a TrackingMap with some entries
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>();
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);

        // 1. Equality with a plain Map that has the same entries
        Map<String, Integer> plainMapSame = new HashMap<>();
        plainMapSame.put("a", 1);
        plainMapSame.put("b", 2);
        assertTrue("TrackingMap should be equal to a Map with identical entries",
                trackingMap.equals(plainMapSame));

        // 2. Equality with a plain Map that differs
        Map<String, Integer> plainMapDiff = new HashMap<>(plainMapSame);
        plainMapDiff.put("c", 3);
        assertFalse("TrackingMap should not be equal to a Map with different entries",
                trackingMap.equals(plainMapDiff));

        // 3. Equality with another TrackingMap containing the same entries
        TrackingMap<String, Integer> anotherTrackingMap = new TrackingMap<String, Integer>();
        anotherTrackingMap.put("a", 1);
        anotherTrackingMap.put("b", 2);
        assertTrue("Two TrackingMaps with identical entries should be equal",
                trackingMap.equals(anotherTrackingMap));

        // 4. Equality with null
        assertFalse("TrackingMap should not be equal to null", trackingMap.equals(null));

        // 5. Equality with an object of a different type
        assertFalse("TrackingMap should not be equal to an object of a non‑Map type",
                trackingMap.equals("not a map"));
    }
}
