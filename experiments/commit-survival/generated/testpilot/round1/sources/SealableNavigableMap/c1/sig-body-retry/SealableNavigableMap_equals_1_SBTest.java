package com.cedarsoftware.util;

import org.junit.Test;

import java.util.NavigableMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create two SealableNavigableMap instances with identical contents.
        // The constructor requires a backing NavigableMap, so we supply a new TreeMap.
        SealableNavigableMap<String, Integer> mapA = new SealableNavigableMap<>(new TreeMap<>());
        mapA.put("one", 1);
        mapA.put("two", 2);

        SealableNavigableMap<String, Integer> mapB = new SealableNavigableMap<>(new TreeMap<>());
        mapB.put("one", 1);
        mapB.put("two", 2);

        // Equality should hold when contents are the same.
        assertTrue("Maps with identical entries should be equal", mapA.equals(mapB));

        // Equality should also hold when compared directly to the underlying NavigableMap.
        NavigableMap<String, Integer> rawMap = new TreeMap<>();
        rawMap.put("one", 1);
        rawMap.put("two", 2);
        assertTrue("SealableNavigableMap should be equal to an equivalent NavigableMap",
                mapA.equals(rawMap));

        // Changing the content of one map must break equality.
        mapB.put("three", 3);
        assertFalse("Maps with different entries must not be equal", mapA.equals(mapB));

        // Equality must be false when compared with null.
        assertFalse("Map must not be equal to null", mapA.equals(null));

        // After sealing, equality semantics must remain unchanged.
        mapA.seal(); // make mapA immutable

        // Re‑create an identical map to compare with the sealed instance.
        SealableNavigableMap<String, Integer> mapC = new SealableNavigableMap<>(new TreeMap<>());
        mapC.put("one", 1);
        mapC.put("two", 2);
        assertTrue("Sealed map should still be equal to another map with the same entries",
                mapA.equals(mapC));
    }
}
