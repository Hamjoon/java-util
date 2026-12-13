package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#equals(Object)}.
 */
public class TrackingMap_equals_8_SDUTest {

    @Test
    public void testEquals() {
        // --- equal TrackingMap instances ---
        TrackingMap<String, Integer> mapA = new TrackingMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        TrackingMap<String, Integer> mapB = new TrackingMap<>();
        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("three", 3);

        assertTrue("Two TrackingMaps with identical contents should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // --- equal to a plain HashMap with same entries ---
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put("three", 3);

        assertTrue("TrackingMap should be equal to a regular Map with the same entries", mapA.equals(plainMap));
        assertTrue("Regular Map should be equal to TrackingMap with the same entries", plainMap.equals(mapA));

        // --- inequality when a different entry is present ---
        mapB.put("four", 4);
        assertFalse("TrackingMaps with different contents should not be equal", mapA.equals(mapB));
        assertFalse("Equality should be symmetric for unequal maps", mapB.equals(mapA));

        // --- inequality when values differ ---
        TrackingMap<String, Integer> mapC = new TrackingMap<>();
        mapC.put("one", 10); // different value
        mapC.put("two", 2);
        mapC.put("three", 3);
        assertFalse("Maps with same keys but different values should not be equal", mapA.equals(mapC));

        // --- null comparison ---
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // --- comparison with unrelated type ---
        assertFalse("Map should not be equal to an object of a different class", mapA.equals("some string"));
    }
}
