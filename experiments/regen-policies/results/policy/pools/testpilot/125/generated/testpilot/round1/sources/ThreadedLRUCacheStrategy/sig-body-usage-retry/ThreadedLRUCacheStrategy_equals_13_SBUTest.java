package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_SBUTest {

    @Test
    public void testEquals() {
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor.
        // It requires a maximum size (and optionally a concurrency level).
        // A small size is sufficient for this test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // 1. Reflexive: object must equal itself
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("one", 1);
        sameEntries.put("two", 2);
        assertTrue("Cache should be equal to a Map with identical entry set", cache.equals(sameEntries));

        // 3. Inequality with a Map that differs in entries
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("one", 1);
        differentEntries.put("three", 3);
        assertFalse("Cache should not be equal to a Map with a different entry set", cache.equals(differentEntries));

        // 4. Inequality with a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cache.equals("not a map"));

        // 5. Inequality with null
        assertFalse("Cache should not be equal to null", cache.equals(null));
    }
}
