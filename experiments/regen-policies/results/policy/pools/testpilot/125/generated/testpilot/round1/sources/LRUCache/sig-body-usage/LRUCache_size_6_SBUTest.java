package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_size_6_SBUTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum size of 3 using the locking strategy
        int maxSize = 3;
        LRUCache<String, Integer> cache = new LRUCache<>(maxSize, new LockingLRUCacheStrategy<>());

        // Initially the cache should be empty
        assertEquals(0, cache.size());

        // Add two entries and verify the size
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(2, cache.size());

        // Remove one entry and verify the size decreases
        cache.remove("one");
        assertEquals(1, cache.size());

        // Add more entries than the maximum capacity to trigger eviction
        cache.put("three", 3);
        cache.put("four", 4);
        cache.put("five", 5);

        // Size must never exceed the configured maximum
        assertEquals(maxSize, cache.size());

        // The least‑recently‑used entry ("two") should have been evicted
        assertNull(cache.get("two"));
        // Size should still be the maximum after eviction
        assertEquals(maxSize, cache.size());
    }
}
