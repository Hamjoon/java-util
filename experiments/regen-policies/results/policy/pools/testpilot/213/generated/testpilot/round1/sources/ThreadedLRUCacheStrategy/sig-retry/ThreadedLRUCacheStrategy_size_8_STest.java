package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_8_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 2 entries.
        // The ThreadedLRUCacheStrategy constructor expects two int arguments:
        //   1) the maximum number of entries
        //   2) the concurrency level (number of internal segments/threads)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 2);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add first entry and verify size increments.
        cache.put("first", 1);
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add second entry and verify size increments to the max capacity.
        cache.put("second", 2);
        assertEquals("Cache size should be 2 after two puts (max capacity)", 2, cache.size());

        // Adding a third entry should cause the LRU entry to be evicted,
        // leaving the size unchanged at the maximum capacity.
        cache.put("third", 3);
        assertEquals("Cache size should remain at max capacity (2) after eviction", 2, cache.size());

        // Verify that the cache still reports the correct size after a clear operation.
        cache.clear();
        assertEquals("Cache size should be 0 after clear()", 0, cache.size());
    }
}
