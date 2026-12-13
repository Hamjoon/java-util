package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SDUTest {

    @Test
    public void testEquals() {
        // Create two maps with identical contents
        AbstractConcurrentNullSafeMap<String, Integer> map1 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        map1.put("alpha", 1);
        map1.put("beta", 2);
        map2.put("alpha", 1);
        map2.put("beta", 2);

        // Reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric & same contents
        assertTrue("Maps with identical entries should be equal (map1.equals(map2))", map1.equals(map2));
        assertTrue("Maps with identical entries should be equal (map2.equals(map1))", map2.equals(map1));

        // Different value for a key
        AbstractConcurrentNullSafeMap<String, Integer> mapDiffValue =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapDiffValue.put("alpha", 1);
        mapDiffValue.put("beta", 99);
        assertFalse("Maps differing by a value should not be equal", map1.equals(mapDiffValue));

        // Different key set
        AbstractConcurrentNullSafeMap<String, Integer> mapDiffKey =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapDiffKey.put("alpha", 1);
        mapDiffKey.put("gamma", 2);
        assertFalse("Maps differing by a key should not be equal", map1.equals(mapDiffKey));

        // Compare with null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Compare with an object of a different type
        Map<String, Integer> plainMap = java.util.Collections.singletonMap("alpha", 1);
        assertFalse("Map should not be equal to an object of a different type", map1.equals(plainMap));

        // Compare with a map that has the same entries but is a different concrete implementation
        java.util.HashMap<String, Integer> hashMap = new java.util.HashMap<>();
        hashMap.put("alpha", 1);
        hashMap.put("beta", 2);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to any Map with the same entries", map1.equals(hashMap));
        assertTrue("Equality should be symmetric with a regular Map", hashMap.equals(map1));
    }
}
