package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LRUCache_equals_15_SBTest {

    @Test
    public void testEquals() {
        // ----- default (LockingLRUCacheStrategy) -----
        // The LRUCache constructor requires a cleanup delay of at least 10 ms.
        // Use a minimal valid delay (10 ms) to keep the test fast.
        LRUCache<Integer, String> lockCache = new LRUCache<>(5, 10L);
        lockCache.put(1, "one");
        lockCache.put(2, "two");

        Map<Integer, String> sameMap = new HashMap<>();
        sameMap.put(1, "one");
        sameMap.put(2, "two");

        // same contents → true
        assertTrue("Cache should be equal to a map with the same entries",
                lockCache.equals(sameMap));

        Map<Integer, String> differentMap = new HashMap<>();
        differentMap.put(1, "one");
        differentMap.put(2, "different");

        // different values → false
        assertFalse("Cache should not be equal to a map with different values",
                lockCache.equals(differentMap));

        // non‑Map object → false
        assertFalse("Cache should not be equal to a non‑Map object",
                lockCache.equals("not a map"));

        // ----- threaded (ThreadedLRUCacheStrategy) -----
        // concurrencyLevel > 1 forces the threaded strategy.
        // Provide both a concurrency level and a valid cleanup delay.
        LRUCache<Integer, String> threadedCache = new LRUCache<>(5, 2, 10L);
        threadedCache.put(10, "ten");
        threadedCache.put(20, "twenty");

        Map<Integer, String> threadedMap = new HashMap<>();
        threadedMap.put(10, "ten");
        threadedMap.put(20, "twenty");

        // same contents with threaded strategy → true
        assertTrue("Threaded cache should be equal to a map with the same entries",
                threadedCache.equals(threadedMap));
    }
}
