package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SBDTest {

    @Test
    public void testEquals() {
        // Create first AbstractConcurrentNullSafeMap and populate it
        AbstractConcurrentNullSafeMap<String, Integer> map1 = new AbstractConcurrentNullSafeMap<>();
        map1.put("a", 1);
        map1.put(null, 2);          // null key is allowed
        map1.put("c", null);        // null value is allowed

        // Create a standard HashMap with the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put(null, 2);
        hashMap.put("c", null);

        // Equality with a different Map implementation but same content
        assertTrue("Map should be equal to a HashMap with identical entries", map1.equals(hashMap));
        // HashMap's equals should also consider them equal
        assertTrue("HashMap should be equal to the AbstractConcurrentNullSafeMap with identical entries", hashMap.equals(map1));

        // Reflexivity
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Inequality when the other map has a different size
        AbstractConcurrentNullSafeMap<String, Integer> mapDifferentSize = new AbstractConcurrentNullSafeMap<>();
        mapDifferentSize.put("a", 1);
        mapDifferentSize.put(null, 2);
        // missing the ("c", null) entry
        assertFalse("Maps with different sizes must not be equal", map1.equals(mapDifferentSize));

        // Inequality when a value differs
        AbstractConcurrentNullSafeMap<String, Integer> mapDifferentValue = new AbstractConcurrentNullSafeMap<>();
        mapDifferentValue.put("a", 1);
        mapDifferentValue.put(null, 99); // different value for null key
        mapDifferentValue.put("c", null);
        assertFalse("Maps with different values must not be equal", map1.equals(mapDifferentValue));

        // Inequality when compared with a non‑Map object
        assertFalse("Map must not be equal to an object of a different type", map1.equals("not a map"));
    }
}
