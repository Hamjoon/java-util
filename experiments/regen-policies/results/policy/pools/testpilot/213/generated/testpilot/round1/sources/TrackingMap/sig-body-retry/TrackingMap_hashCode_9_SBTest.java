package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#hashCode()} implementation.
 * The contract of {@code hashCode()} for a Map is that it must be equal to the
 * hash code of any other Map that contains the same mappings.  This test
 * verifies that {@code TrackingMap} follows that contract by comparing its
 * hash code to that of a plain {@code HashMap} with identical contents,
 * and also ensures that changes to the map are reflected in the hash code.
 */
public class TrackingMap_hashCode_9_SBTest {

    @Test
    public void testHashCode() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we initialise it
        // with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);

        // Build a regular HashMap with the same entries.
        Map<String, Integer> referenceMap = new HashMap<>();
        referenceMap.put("one", 1);
        referenceMap.put("two", 2);
        referenceMap.put("three", 3);

        // The hash codes must be equal because the mappings are identical.
        assertEquals("Hash code should match that of an equivalent HashMap",
                     referenceMap.hashCode(),
                     trackingMap.hashCode());

        // Modify the TrackingMap and verify that the hash code changes accordingly.
        trackingMap.remove("two");
        referenceMap.remove("two");

        assertEquals("Hash code should reflect removal of an entry",
                     referenceMap.hashCode(),
                     trackingMap.hashCode());

        // Add a new entry and check again.
        trackingMap.put("four", 4);
        referenceMap.put("four", 4);

        assertEquals("Hash code should reflect addition of a new entry",
                     referenceMap.hashCode(),
                     trackingMap.hashCode());
    }
}
