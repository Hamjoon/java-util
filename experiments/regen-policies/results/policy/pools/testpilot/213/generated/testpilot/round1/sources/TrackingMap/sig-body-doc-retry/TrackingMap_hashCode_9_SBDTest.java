package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test that {@link TrackingMap#hashCode()} behaves the same as the underlying {@link Map}
 * implementation. The original test failed because {@code TrackingMap} does not provide a
 * no‑argument constructor, so the diamond operator could not infer the generic types.
 * The test now explicitly supplies a backing {@code HashMap} to the constructor.
 */
public class TrackingMap_hashCode_9_SBDTest {

    @Test
    public void testHashCode() {
        // Create a TrackingMap with an explicit backing HashMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);

        // Create a regular HashMap with the same entries
        Map<String, Integer> regularMap = new HashMap<String, Integer>();
        regularMap.put("one", 1);
        regularMap.put("two", 2);
        regularMap.put("three", 3);

        // The hash codes must be equal because TrackingMap delegates to its internal map
        assertEquals("Hash code should match underlying map's hash code",
                regularMap.hashCode(), trackingMap.hashCode());

        // Modify both maps in the same way and verify hash codes stay in sync
        trackingMap.put("four", 4);
        regularMap.put("four", 4);
        assertEquals("Hash code after addition should still match underlying map",
                regularMap.hashCode(), trackingMap.hashCode());

        // Remove an entry from both maps and verify hash codes remain equal
        trackingMap.remove("two");
        regularMap.remove("two");
        assertEquals("Hash code after removal should match underlying map",
                regularMap.hashCode(), trackingMap.hashCode());
    }
}
