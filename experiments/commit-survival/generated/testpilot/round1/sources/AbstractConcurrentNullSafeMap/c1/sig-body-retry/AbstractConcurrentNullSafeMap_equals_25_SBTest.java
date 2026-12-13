package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBTest {

    @Test
    public void testEquals() {
        // Create two concrete instances of the abstract class using a ConcurrentHashMap as the backing map
        AbstractConcurrentNullSafeMap<String, Integer> map1 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        map1.put("a", 1);
        map1.put("b", null);

        // Reflexive: map should equal itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric with another instance having the same entries
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        map2.put("a", 1);
        map2.put("b", null);
        assertTrue("Maps with identical contents should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Equality with a standard HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", null);
        assertTrue("AbstractConcurrentNullSafeMap should equal a regular Map with same entries", map1.equals(hashMap));

        // Different size -> not equal
        map2.put("c", 3);
        assertFalse("Maps with different sizes should not be equal", map1.equals(map2));

        // Missing key in other map -> not equal
        Map<String, Integer> smallerMap = new HashMap<>();
        smallerMap.put("a", 1);
        assertFalse("Map should not be equal to another map missing a key", map1.equals(smallerMap));

        // Same size but different value -> not equal
        map2.remove("c");
        map2.put("b", 2); // change value for key "b"
        assertFalse("Maps with same keys but different values should not be equal", map1.equals(map2));

        // Null vs non‑null value for same key -> not equal
        map2.put("b", null);
        map2.put("a", null);
        assertFalse("Maps with same size but a null value where the other has non‑null should not be equal", map1.equals(map2));

        // Comparison with a non‑Map object -> not equal
        assertFalse("Map should not be equal to an object of a different type", map1.equals("not a map"));
    }
}
