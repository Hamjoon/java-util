package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_equals_8_SBUTest {

    @Test
    public void testEquals() {
        // Explicit generic type arguments are required for the diamond operator
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>();
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // A regular HashMap with the same entries should be equal
        Map<String, Integer> matchingMap = new HashMap<>();
        matchingMap.put("one", 1);
        matchingMap.put("two", 2);
        assertTrue("TrackingMap should be equal to a Map with identical entries",
                trackingMap.equals(matchingMap));
        // HashMap's equals is symmetric, so also test the reverse direction
        assertTrue("HashMap should be equal to TrackingMap with identical entries",
                matchingMap.equals(trackingMap));

        // A Map with different content must not be equal
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);
        differentMap.put("two", 99);
        assertFalse("TrackingMap must not be equal to a Map with different values",
                trackingMap.equals(differentMap));

        // Non‑Map objects must return false
        assertFalse("TrackingMap must not be equal to a non‑Map object",
                trackingMap.equals("not a map"));
        // Null must also return false
        assertFalse("TrackingMap must not be equal to null",
                trackingMap.equals(null));
    }
}
