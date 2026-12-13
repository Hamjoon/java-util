package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link LRUCache#equals(Object)}.
 */
public class LRUCache_equals_15_SBTest {

    @Test
    public void testEquals() {
        // Create an LRUCache with a simple locking strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new LockingLRUCacheStrategy<Integer, String>());
        cache.put(1, "one");
        cache.put(2, "two");

        // 1. Equality with itself
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries
        Map<Integer, String> sameMap = new HashMap<>();
        sameMap.put(1, "one");
        sameMap.put(2, "two");
        assertTrue("Cache should be equal to a Map with identical entries", cache.equals(sameMap));

        // 3. Inequality with a Map that differs in content
        Map<Integer, String> differentMap = new HashMap<>();
        differentMap.put(1, "one");
        differentMap.put(2, "different");
        assertFalse("Cache should not be equal to a Map with different entries", cache.equals(differentMap));

        // 4. Inequality with a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cache.equals("not a map"));

        // 5. Inequality with null
        assertFalse("Cache should not be equal to null", cache.equals(null));
    }
}
