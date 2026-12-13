package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SBUTest {

    @Test
    public void testEquals() {
        // Create two identical LockingLRUCacheStrategy instances (capacity 2 is enough for the test data)
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(2);
        cache1.put("a", 1);
        cache1.put("b", 2);

        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(2);
        cache2.put("a", 1);
        cache2.put("b", 2);

        // Equality with itself
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Equality with another identical cache (both are Maps)
        assertTrue("Two caches with same entries should be equal", cache1.equals(cache2));
        assertTrue("Symmetric equality should hold", cache2.equals(cache1));

        // Equality with a plain HashMap having the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertTrue("Cache should be equal to a Map with same entries", cache1.equals(plainMap));
        assertTrue("Map should be equal to the cache with same entries", plainMap.equals(cache1));

        // Inequality with a Map that has different content
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("a", 1); // missing entry "b"
        assertFalse("Cache should not be equal to a Map with different entries", cache1.equals(differentMap));

        // Inequality with a non‑Map object
        String notAMap = "I am not a map";
        assertFalse("Cache should not be equal to a non‑Map object", cache1.equals(notAMap));
    }
}
