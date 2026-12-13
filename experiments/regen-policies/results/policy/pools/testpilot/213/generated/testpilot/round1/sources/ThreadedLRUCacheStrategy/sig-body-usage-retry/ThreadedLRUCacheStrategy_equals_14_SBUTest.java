package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@code equals(Object)} implementation of {@link ThreadedLRUCacheStrategy}.
 * The original test failed because {@link ThreadedLRUCacheStrategy} does not have a
 * no‑arg constructor – it requires the maximum cache size and the concurrency level.
 * This version supplies reasonable default values (10 entries, concurrency level 2)
 * and uses the generic type parameters explicitly to avoid unchecked warnings.
 */
public class ThreadedLRUCacheStrategy_equals_14_SBUTest {

    @Test
    public void testEquals() {
        // Create a cache and populate it
        ThreadedLRUCacheStrategy<Object, Object> cache1 = new ThreadedLRUCacheStrategy<>(10, 2);
        cache1.put("key1", "value1");
        cache1.put("key2", 42);

        // 1. Reflexive – the cache must equal itself
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // 2. Equality with another ThreadedLRUCacheStrategy having the same entries
        ThreadedLRUCacheStrategy<Object, Object> cache2 = new ThreadedLRUCacheStrategy<>(10, 2);
        cache2.put("key1", "value1");
        cache2.put("key2", 42);
        assertTrue("Two caches with identical entries should be equal", cache1.equals(cache2));

        // 3. Equality with a plain Map that has an identical entry set
        Map<Object, Object> plainMap = new HashMap<>();
        plainMap.put("key1", "value1");
        plainMap.put("key2", 42);
        assertTrue("Cache should be equal to a Map with the same entry set", cache1.equals(plainMap));

        // 4. Inequality with a Map that differs in at least one entry
        Map<Object, Object> differentMap = new HashMap<>();
        differentMap.put("key1", "value1");
        differentMap.put("key2", 99); // different value
        assertFalse("Cache should not be equal to a Map with a different entry set", cache1.equals(differentMap));

        // 5. Inequality with an object that is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache1.equals("not a map"));
    }
}
