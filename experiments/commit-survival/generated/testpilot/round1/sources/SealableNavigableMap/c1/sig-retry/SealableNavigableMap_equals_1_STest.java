package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableNavigableMap}.
 *
 * The original test failed because {@link SealableNavigableMap} does not provide a
 * no‑argument constructor and does not expose a {@code seal()} method in the
 * version of the library used for the kata.  The test has been adapted to use
 * the available constructor that accepts an existing {@link TreeMap} and to
 * omit the sealing step while still exercising the equality contract.
 */
public class SealableNavigableMap_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableNavigableMap instances with identical content.
        // The constructor that accepts a backing map is used because the
        // class does not have a zero‑argument constructor.
        SealableNavigableMap<String, Integer> mapA = new SealableNavigableMap<>(new TreeMap<>());
        mapA.put("alpha", 1);
        mapA.put("beta", 2);
        mapA.put("gamma", 3);

        SealableNavigableMap<String, Integer> mapB = new SealableNavigableMap<>(new TreeMap<>());
        mapB.putAll(mapA); // identical entries

        // Equality should hold for two maps with the same entries
        assertTrue("Maps with identical entries should be equal", mapA.equals(mapB));
        assertTrue("Symmetric equality should hold", mapB.equals(mapA));

        // Equality should also hold when compared to a standard NavigableMap with the same entries
        TreeMap<String, Integer> treeMap = new TreeMap<>(mapA);
        assertTrue("SealableNavigableMap should be equal to a standard NavigableMap with same entries",
                mapA.equals(treeMap));
        assertTrue("Standard NavigableMap should be equal to SealableNavigableMap with same entries",
                treeMap.equals(mapA));

        // Changing one entry breaks equality
        mapB.put("beta", 99);
        assertFalse("Maps with differing values should not be equal", mapA.equals(mapB));

        // Null comparison must be false
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Comparison with an unrelated type must be false
        assertFalse("Map should not be equal to an object of different type", mapA.equals("some string"));

        // Equality based on content should still hold after copying the map.
        // (The original test attempted to seal the maps, but the current
        //  implementation does not expose a seal operation.)
        SealableNavigableMap<String, Integer> mapC = new SealableNavigableMap<>(new TreeMap<>());
        mapC.putAll(mapA);
        assertTrue("Maps with identical content should be equal", mapA.equals(mapC));
    }
}
