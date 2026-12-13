package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_SUTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 5 entries
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(5);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Fill the cache up to its capacity
        for (int i = 0; i < 5; i++) {
            cache.put("key" + i, i);
        }
        assertEquals("Cache size should equal its capacity after filling", 5, cache.size());

        // Add more entries than the capacity – the LRU policy should evict old entries
        // and the size must stay at the configured maximum (5)
        for (int i = 5; i < 8; i++) {
            cache.put("key" + i, i);
        }
        assertEquals("Cache size must not exceed its maximum capacity", 5, cache.size());

        // At this point the cache contains keys 3,4,5,6,7 (keys 0‑2 have been evicted)
        // Remove a known present key and verify the size decreases
        cache.remove("key5");
        assertEquals("Cache size should decrease after a successful removal", 4, cache.size());

        // Clear the cache and verify that size returns to zero
        cache.clear();
        assertEquals("Cache size should be zero after clear()", 0, cache.size());
    }
}
