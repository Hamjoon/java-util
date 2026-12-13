package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code hashCode()} implementation of {@link TrackingMap}.
 * The method simply delegates to the internal map, so the hash code
 * must be identical to that of a standard {@link java.util.HashMap}
 * containing the same entries.
 */
public class TrackingMap_hashCode_9_SBTest {

    @Test
    public void testHashCode() {
        // Create a backing map for the TrackingMap (TrackingMap does not have a no‑arg constructor)
        Map<String, Integer> backingMap = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backingMap);

        // Populate both maps with the same entries
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        Map<String, Integer> referenceMap = new HashMap<>();
        referenceMap.put("one", 1);
        referenceMap.put("two", 2);

        // The hash codes must be equal because TrackingMap delegates to its internal map
        assertEquals("Hash code should match that of an equivalent HashMap",
                referenceMap.hashCode(), trackingMap.hashCode());

        // Modify both maps in the same way and verify hash codes stay in sync
        trackingMap.put("three", 3);
        referenceMap.put("three", 3);
        assertEquals("Hash code should reflect added entry",
                referenceMap.hashCode(), trackingMap.hashCode());

        // Remove an entry and verify again
        trackingMap.remove("one");
        referenceMap.remove("one");
        assertEquals("Hash code should reflect removed entry",
                referenceMap.hashCode(), trackingMap.hashCode());

        // Ensure that a different set of entries yields a different hash code
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("alpha", 100);
        differentMap.put("beta", 200);
        assertNotEquals("Different content should produce a different hash code",
                differentMap.hashCode(), trackingMap.hashCode());
    }
}
