package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SBDUTest {

    @Test
    public void testSize() {
        // Create a cache with a modest maximum size
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add a few entries and verify the size grows accordingly
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Cache size after three puts", 3, cache.size());

        // Removing an entry should decrement the size
        cache.remove("two");
        assertEquals("Cache size after removing one entry", 2, cache.size());

        // Re‑inserting an existing key must not change the size
        cache.put("one", 10);
        assertEquals("Cache size after updating an existing key", 2, cache.size());

        // Fill the cache beyond its max capacity to trigger eviction.
        // The cache capacity is 5, so after adding the sixth distinct key,
        // the size should be capped at 5.
        cache.put("four", 4);
        cache.put("five", 5);
        cache.put("six", 6); // This should cause the LRU entry to be evicted
        assertEquals("Cache size should not exceed the configured max size", 5, cache.size());
    }
}
