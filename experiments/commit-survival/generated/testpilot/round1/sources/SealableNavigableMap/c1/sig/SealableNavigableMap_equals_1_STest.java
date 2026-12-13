package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableNavigableMap}.
 */
public class SealableNavigableMap_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableNavigableMap instances with identical content
        SealableNavigableMap<String, Integer> mapA = new SealableNavigableMap<>();
        mapA.put("alpha", 1);
        mapA.put("beta", 2);
        mapA.put("gamma", 3);

        SealableNavigableMap<String, Integer> mapB = new SealableNavigableMap<>();
        mapB.putAll(mapA); // identical entries

        // Equality should hold for two maps with the same entries
        assertTrue("Maps with identical entries should be equal", mapA.equals(mapB));
        assertTrue("Symmetric equality should hold", mapB.equals(mapA));

        // Equality should also hold when compared to a standard NavigableMap with the same entries
        TreeMap<String, Integer> treeMap = new TreeMap<>(mapA);
        assertTrue("SealableNavigableMap should be equal to a standard NavigableMap with same entries", mapA.equals(treeMap));
        assertTrue("Standard NavigableMap should be equal to SealableNavigableMap with same entries", treeMap.equals(mapA));

        // Changing one entry breaks equality
        mapB.put("beta", 99);
        assertFalse("Maps with differing values should not be equal", mapA.equals(mapB));

        // Null comparison must be false
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Comparison with an unrelated type must be false
        assertFalse("Map should not be equal to an object of different type", mapA.equals("some string"));

        // After sealing both maps, equality based on content should still hold
        mapA.seal();
        SealableNavigableMap<String, Integer> mapC = new SealableNavigableMap<>();
        mapC.putAll(mapA);
        mapC.seal();
        assertTrue("Sealed maps with identical content should be equal", mapA.equals(mapC));
    }
}
