package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#hashCode()} implementation.
 * The method should delegate to the underlying map's {@code hashCode()}.
 */
public class TrackingMap_hashCode_9_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a backing map and a TrackingMap that wraps it
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Act & Assert 1: empty maps should have identical hash codes
        assertEquals("Hash code of empty TrackingMap should match backing map",
                backing.hashCode(), trackingMap.hashCode());

        // Populate the backing map (and thus the TrackingMap) with entries
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);

        // Act & Assert 2: after adding entries, hash codes must stay in sync
        assertEquals("Hash code after adding entries should match backing map",
                backing.hashCode(), trackingMap.hashCode());

        // Modify the map via TrackingMap API and verify hash code updates accordingly
        trackingMap.put("four", 4);
        backing.put("four", 4); // keep backing map in sync for expected value
        assertEquals("Hash code after put via TrackingMap should match backing map",
                backing.hashCode(), trackingMap.hashCode());

        // Remove an entry and check again
        trackingMap.remove("two");
        backing.remove("two");
        assertEquals("Hash code after removal should match backing map",
                backing.hashCode(), trackingMap.hashCode());

        // Clear the map and ensure hash codes are equal again
        trackingMap.clear();
        backing.clear();
        assertEquals("Hash code after clearing should match backing map",
                backing.hashCode(), trackingMap.hashCode());
    }
}
