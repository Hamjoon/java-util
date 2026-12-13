package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBDTest {

    /**
     * Helper method to create an {@link AbstractConcurrentNullSafeMap} with an empty backing
     * {@link ConcurrentHashMap}. The class is abstract, so we create an anonymous subclass.
     */
    private static <K, V> AbstractConcurrentNullSafeMap<K, V> newMap() {
        return new AbstractConcurrentNullSafeMap<K, V>(new ConcurrentHashMap<>()) {};
    }

    @Test
    public void testEquals() {
        // Create first map and populate it with a mix of normal, null key and null value entries
        AbstractConcurrentNullSafeMap<String, Integer> map1 = newMap();
        map1.put("a", 1);
        map1.put(null, 2);          // null key
        map1.put("c", null);        // null value

        // Reflexive: map should equal itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Create a second map with exactly the same contents
        AbstractConcurrentNullSafeMap<String, Integer> map2 = newMap();
        map2.put("a", 1);
        map2.put(null, 2);
        map2.put("c", null);

        // Symmetric equality with another AbstractConcurrentNullSafeMap
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Equality with a standard HashMap that has the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put(null, 2);
        hashMap.put("c", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries",
                map1.equals(hashMap));
        assertTrue("Regular Map should be equal to AbstractConcurrentNullSafeMap with same entries",
                hashMap.equals(map1));

        // Different value for an existing key
        AbstractConcurrentNullSafeMap<String, Integer> mapDiffValue = newMap();
        mapDiffValue.put("a", 99);   // different value
        mapDiffValue.put(null, 2);
        mapDiffValue.put("c", null);
        assertFalse("Maps differing by a value should not be equal", map1.equals(mapDiffValue));

        // Different size (extra entry)
        AbstractConcurrentNullSafeMap<String, Integer> mapExtra = newMap();
        mapExtra.putAll(map1);
        mapExtra.put("extra", 5);
        assertFalse("Maps with different sizes should not be equal", map1.equals(mapExtra));

        // Comparison with a non‑Map object
        assertFalse("Map should not be equal to an object of a different type", map1.equals("not a map"));

        // Comparison with null
        assertFalse("Map should not be equal to null", map1.equals(null));
    }
}
