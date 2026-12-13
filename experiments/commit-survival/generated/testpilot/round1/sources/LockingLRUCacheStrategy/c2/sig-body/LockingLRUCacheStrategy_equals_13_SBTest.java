package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create first cache and populate it
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(5);
        cache1.put("a", 1);
        cache1.put("b", 2);

        // Reflexive: object must be equal to itself
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Symmetric equality with another LockingLRUCacheStrategy having the same entries
        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(5);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertTrue("Caches with identical entry sets should be equal", cache1.equals(cache2));
        assertTrue("Equality should be symmetric", cache2.equals(cache1));

        // Equality with a plain Map that has the same entry set
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertTrue("Cache should be equal to a Map with the same entries", cache1.equals(plainMap));

        // Inequality when the other map has a different entry set
        LockingLRUCacheStrategy<String, Integer> cache3 = new LockingLRUCacheStrategy<>(5);
        cache3.put("a", 1);
        cache3.put("c", 3);
        assertFalse("Caches with different entry sets should not be equal", cache1.equals(cache3));

        // Inequality when the other object is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache1.equals("not a map"));
    }
}
