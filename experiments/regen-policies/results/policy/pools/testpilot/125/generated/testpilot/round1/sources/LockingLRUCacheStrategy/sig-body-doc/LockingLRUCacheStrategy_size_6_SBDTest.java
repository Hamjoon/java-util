package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SBDTest {

    @Test
    public void testSize() {
        // Create a cache with a reasonable capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // The cache should be empty initially.
        assertEquals("Initial size should be 0", 0, cache.size());

        // Add a few entries and verify the size grows accordingly.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Size after three puts", 3, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("two");
        assertEquals("Size after removal", 2, cache.size());

        // Clear the cache and verify the size returns to zero.
        cache.clear();
        assertEquals("Size after clear", 0, cache.size());
    }
}
