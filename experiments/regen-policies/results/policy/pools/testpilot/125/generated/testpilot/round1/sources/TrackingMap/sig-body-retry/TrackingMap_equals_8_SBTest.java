package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for {@link TrackingMap#equals(Object)}.
 *
 * The original test failed to compile because {@code TrackingMap} does not provide a
 * no‑argument constructor, so the generic type arguments could not be inferred.
 * The fix supplies a concrete backing map to the constructor, allowing the generic
 * types to be resolved correctly.
 */
public class TrackingMap_equals_8_SBTest {

    @Test
    public void testEquals() {
        // Create a TrackingMap with an empty backing map and populate it
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // Create a regular HashMap with the same entries
        Map<String, Integer> matchingMap = new HashMap<>();
        matchingMap.put("one", 1);
        matchingMap.put("two", 2);

        // Equality should succeed when the other object is a Map with identical contents
        assertTrue("TrackingMap should be equal to a Map with the same entries",
                trackingMap.equals(matchingMap));

        // Equality should also succeed when the other Map is a different implementation but has the same entries
        Map<String, Integer> anotherMatchingMap = new HashMap<>();
        anotherMatchingMap.putAll(matchingMap);
        assertTrue("TrackingMap should be equal to another Map implementation with the same entries",
                trackingMap.equals(anotherMatchingMap));

        // Different content should cause inequality
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1); // missing "two"
        assertFalse("TrackingMap should not be equal to a Map with different entries",
                trackingMap.equals(differentMap));

        // Null should never be equal
        assertFalse("TrackingMap should not be equal to null",
                trackingMap.equals(null));

        // Non‑Map objects should never be equal
        assertFalse("TrackingMap should not be equal to a non‑Map object",
                trackingMap.equals("not a map"));
    }
}
