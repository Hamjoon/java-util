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
        // Prepare a backing map with some data
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);

        // Create a TrackingMap that wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // 1. Equality with another Map having the same entries (plain HashMap)
        Map<String, Integer> plainMapSame = new HashMap<>();
        plainMapSame.put("one", 1);
        plainMapSame.put("two", 2);
        assertTrue("TrackingMap should be equal to a plain Map with identical entries",
                trackingMap.equals(plainMapSame));

        // 2. Equality with another TrackingMap having the same entries
        TrackingMap<String, Integer> anotherTracking = new TrackingMap<>(new HashMap<>(backing));
        assertTrue("Two TrackingMap instances with identical content should be equal",
                trackingMap.equals(anotherTracking));

        // 3. Inequality with a Map that has different content
        Map<String, Integer> plainMapDiff = new HashMap<>();
        plainMapDiff.put("one", 1);
        plainMapDiff.put("three", 3);
        assertFalse("TrackingMap should not be equal to a Map with different entries",
                trackingMap.equals(plainMapDiff));

        // 4. Inequality with a non‑Map object
        String notAMap = "I am not a map";
        assertFalse("TrackingMap should not be equal to an object that is not a Map",
                trackingMap.equals(notAMap));

        // 5. Inequality with null
        assertFalse("TrackingMap should not be equal to null", trackingMap.equals(null));
    }
}
