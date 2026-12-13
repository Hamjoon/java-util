package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#hashCode()} implementation.
 */
public class TrackingMap_hashCode_9_SBDUTest {

    @Test
    public void testHashCode() {
        // Create first TrackingMap and populate it
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("a", 1);
        map1.put("b", 2);
        map1.put("c", 3);

        // Expected hash code is the same as a regular HashMap with identical entries
        Map<String, Integer> reference = new HashMap<>();
        reference.putAll(map1);
        int expectedHash = reference.hashCode();

        // Verify hashCode matches the reference map
        assertEquals("hashCode should match the underlying map's hashCode", expectedHash, map1.hashCode());

        // Create a second TrackingMap with the same entries
        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("a", 1);
        map2.put("b", 2);
        map2.put("c", 3);

        // Both maps should have identical hash codes
        assertEquals("Two TrackingMaps with identical contents must have the same hashCode",
                map1.hashCode(), map2.hashCode());

        // Change map2 and ensure the hash code changes
        map2.put("d", 4);
        assertNotEquals("Hash code must change after mutating the map",
                map1.hashCode(), map2.hashCode());

        // Remove an entry from map2 and verify hash code reflects the removal
        map2.remove("d");
        assertEquals("After reverting the mutation, hash codes should be equal again",
                map1.hashCode(), map2.hashCode());

        // Verify that a different ordering of insertions does not affect hashCode
        TrackingMap<String, Integer> map3 = new TrackingMap<>(new HashMap<>());
        map3.put("c", 3);
        map3.put("b", 2);
        map3.put("a", 1);
        assertEquals("Hash code must be independent of insertion order",
                map1.hashCode(), map3.hashCode());
    }
}
