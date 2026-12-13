package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#equals(Object)}.
 */
public class CompactMap_equals_12_SDTest {

    @Test
    public void testEquals() {
        // Prepare two CompactMap instances with identical content
        CompactMap<String, Integer> mapA = new CompactMap<>();
        CompactMap<String, Integer> mapB = new CompactMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapB.put("one", 1);
        mapB.put("two", 2);

        // Reflexive
        assertTrue("CompactMap should be equal to itself", mapA.equals(mapA));

        // Symmetric and transitive with another CompactMap having same entries
        assertTrue("Two CompactMaps with same entries should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // Equality with a standard HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        assertTrue("CompactMap should be equal to a regular Map with same entries", mapA.equals(hashMap));
        assertTrue("Regular Map should be equal to CompactMap with same entries", hashMap.equals(mapA));

        // Different value for an existing key
        CompactMap<String, Integer> mapC = new CompactMap<>(mapA);
        mapC.put("two", 99);
        assertFalse("Maps with different values for a key must not be equal", mapA.equals(mapC));

        // Extra key in one map
        CompactMap<String, Integer> mapD = new CompactMap<>(mapA);
        mapD.put("three", 3);
        assertFalse("Maps with different key sets must not be equal", mapA.equals(mapD));

        // Null comparison
        assertFalse("Map must not be equal to null", mapA.equals(null));

        // Different type comparison
        assertFalse("Map must not be equal to an object of unrelated type", mapA.equals("not a map"));
    }
}
