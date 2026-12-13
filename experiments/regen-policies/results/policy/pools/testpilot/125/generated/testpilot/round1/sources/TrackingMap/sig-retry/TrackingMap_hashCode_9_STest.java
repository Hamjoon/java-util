package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#hashCode()}.
 */
public class TrackingMap_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // TrackingMap does not have a zero‑argument constructor; it expects an underlying map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        Map<String, Integer> referenceMap = new HashMap<>();

        // Empty maps must have identical hash codes.
        assertEquals(referenceMap.hashCode(), trackingMap.hashCode());

        // Add an entry – hash codes should stay in sync.
        trackingMap.put("a", 1);
        referenceMap.put("a", 1);
        assertEquals(referenceMap.hashCode(), trackingMap.hashCode());

        // Add a second entry.
        trackingMap.put("b", 2);
        referenceMap.put("b", 2);
        assertEquals(referenceMap.hashCode(), trackingMap.hashCode());

        // Change the value of an existing key.
        trackingMap.put("a", 3);
        referenceMap.put("a", 3);
        assertEquals(referenceMap.hashCode(), trackingMap.hashCode());

        // Remove a key.
        trackingMap.remove("b");
        referenceMap.remove("b");
        assertEquals(referenceMap.hashCode(), trackingMap.hashCode());

        // Verify that the hash code actually changes when the map content changes.
        int hashBefore = trackingMap.hashCode();
        trackingMap.put("c", 4);
        int hashAfter = trackingMap.hashCode();
        assertNotEquals("Hash code should change after modifying the map", hashBefore, hashAfter);
    }
}
