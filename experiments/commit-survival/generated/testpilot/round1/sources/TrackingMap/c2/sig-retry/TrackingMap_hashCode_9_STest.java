package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // Empty maps should have identical hash codes
        TrackingMap<String, Integer> empty1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> empty2 = new TrackingMap<>(new HashMap<>());
        assertEquals("Empty maps must have the same hashCode", empty1.hashCode(), empty2.hashCode());

        // Maps with identical entries (order independent) must have identical hash codes
        TrackingMap<String, Integer> mapA = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> mapB = new TrackingMap<>(new HashMap<>());
        mapA.put("alpha", 1);
        mapA.put("beta", 2);
        mapB.put("beta", 2);
        mapB.put("alpha", 1);
        assertEquals("Maps with same entries must have the same hashCode", mapA.hashCode(), mapB.hashCode());

        // The hash code should be consistent across multiple invocations
        int firstHash = mapA.hashCode();
        int secondHash = mapA.hashCode();
        assertEquals("hashCode must be consistent across calls", firstHash, secondHash);

        // Changing the map must change its hash code
        int hashBeforeChange = mapA.hashCode();
        mapA.put("gamma", 3);
        int hashAfterChange = mapA.hashCode();
        assertNotEquals("hashCode must change when the map content changes", hashBeforeChange, hashAfterChange);

        // The hash code should match that of a regular HashMap with the same entries
        Map<String, Integer> regularMap = new HashMap<>(mapA);
        assertEquals("TrackingMap hashCode should equal HashMap hashCode for same entries",
                regularMap.hashCode(), mapA.hashCode());
    }
}
