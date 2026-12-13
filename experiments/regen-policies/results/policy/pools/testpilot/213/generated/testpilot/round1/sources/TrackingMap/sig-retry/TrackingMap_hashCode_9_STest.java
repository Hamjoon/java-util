package com.cedarsoftware.util;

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
        // TrackingMap does not have a no‑arg constructor; it requires a backing map.
        // Use a plain HashMap as the delegate for each instance.
        TrackingMap<String, Integer> mapA = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> mapB = new TrackingMap<>(new HashMap<>());

        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("three", 3);

        // Their hashCodes must be equal because their contents are equal
        int hashA = mapA.hashCode();
        int hashB = mapB.hashCode();
        assertEquals("Hash codes of equal TrackingMaps should match", hashA, hashB);

        // The hashCode should be consistent across multiple invocations
        assertEquals("Hash code should be stable across calls", hashA, mapA.hashCode());

        // Compare with a standard HashMap having the same entries
        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put("one", 1);
        stdMap.put("two", 2);
        stdMap.put("three", 3);
        assertEquals("TrackingMap hashCode should match HashMap hashCode for same entries",
                     stdMap.hashCode(), mapA.hashCode());

        // Changing the content must change the hashCode
        int oldHash = mapA.hashCode();
        mapA.put("four", 4);
        int newHash = mapA.hashCode();
        assertNotEquals("Hash code must change after modifying the map", oldHash, newHash);

        // Removing an entry also changes the hashCode
        oldHash = mapA.hashCode();
        mapA.remove("two");
        newHash = mapA.hashCode();
        assertNotEquals("Hash code must change after removing an entry", oldHash, newHash);
    }
}
