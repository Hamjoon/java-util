package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#hashCode()}.
 */
public class TrackingMap_hashCode_9_SBDUTest {

    @Test
    public void testHashCode() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we provide a backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<String, Integer>());
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        trackingMap.put("gamma", 3);

        // Create a regular HashMap with the same entries.
        Map<String, Integer> regularMap = new HashMap<>();
        regularMap.put("alpha", 1);
        regularMap.put("beta", 2);
        regularMap.put("gamma", 3);

        // The hash codes should be equal because TrackingMap delegates to its internal map.
        assertEquals("Hash code should match that of an equivalent regular map",
                regularMap.hashCode(), trackingMap.hashCode());

        // Hash code must be stable when the map is not modified.
        int firstHash = trackingMap.hashCode();
        int secondHash = trackingMap.hashCode();
        assertEquals("Hash code should be stable across multiple calls without modification",
                firstHash, secondHash);

        // Changing the map must change the hash code.
        int hashBeforeChange = trackingMap.hashCode();
        trackingMap.put("delta", 4);
        int hashAfterChange = trackingMap.hashCode();
        assertNotEquals("Hash code should change after the map is modified",
                hashBeforeChange, hashAfterChange);
    }
}
